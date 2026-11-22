package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import com.example.emergencylink.persistence.real.Converters.UserConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements user storage and retrieval using an SQL database.
 * Handles additional responder details for users with the FirstResponder type.
 */
public class SQLUserRepository implements UserRepository {

    private final AppDatabaseHelper dbHelper;

    /**
     * Creates the repository using the provided database helper.
     *
     * @param helper the helper used to access the database
     */
    public SQLUserRepository(AppDatabaseHelper helper){this.dbHelper = helper;}


    /**
     * Adds a user to the database and assigns the generated database ID.
     * If the user is a first responder, their responder details are also stored.
     *
     * @param user the user to add
     * @return the user with its assigned database ID
     * @throws IllegalArgumentException if the user is null
     */
    @Override
    public User add(User user) {
        if(user ==null){
            throw new IllegalArgumentException("User must not be null");
        }
        int userId = -1;
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try{
            ContentValues userContentValues = UserConverter.contentValuesFromUser(user);
            userId = (int)db.insert(DbContract.Users.TABLE, SQLiteDatabase.CONFLICT_ABORT,userContentValues);

            //Assign ID from the database.
            user.setId(userId);
            ContentValues firstResponderDetailValues =null;
            if(user.getUserType().equals(UserType.FirstResponder)){
                //Store additional details when the user is a first responder.
                firstResponderDetailValues = UserConverter.getResponderDetailsContentValues(user);
                db.insert(DbContract.ResponderDetails.TABLE,SQLiteDatabase.CONFLICT_ABORT,firstResponderDetailValues);
            }

            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        user.setId(userId);
        return user;
    }

    /**
     * Retrieves a user by ID, including responder details when applicable.
     *
     * @param id the ID of the user to retrieve
     * @return the matching user, or null if no user is found
     */
    @Override
    public User getById(int id) {
        User result = null;
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        //Use the base query to retrieve user information and any associated responder details.
        String userQuery = DbContract.Users.BASE_QUERY +
                " WHERE "+ DbContract.Users.ID + " = ?";
        try(Cursor cursor = db.query(userQuery, new String[]{String.valueOf(id)})){
            if(cursor.moveToFirst()){
                result = UserConverter.getUserFromCursor(cursor);
            }
        }
        return result;
    }


    /**
     * Retrieves all users from the database.
     *
     * @return an ArrayList containing all stored users
     */
    @Override
    public ArrayList<User> getAll() {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String userQuery = DbContract.Users.BASE_QUERY;
        ArrayList<User> result = new ArrayList<>();
        //get users
        try(Cursor cursor = db.query(userQuery)){
            if(cursor.moveToFirst()){
                do{
                    User user = UserConverter.getUserFromCursor(cursor);
                    result.add(user);
                }while(cursor.moveToNext());
            }
        }
        return result;
    }

    /**
     * Finds users matching the non-null criteria in the supplied query.
     * Multiple criteria are combined using AND, and the optional limit restricts the results.
     *
     * @param query the criteria used to search for users
     * @return a list of users matching the query
     */
    @Override
    public List<User> find(UserQuery query) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        List<String> clauses = new ArrayList<>();
        List<String> args = new ArrayList<>();
        ArrayList<User> users = new ArrayList<>();

        //Add a filter and its corresponding argument for each specified query field.
        if(query.getId() !=null){
            clauses.add(DbContract.Users.ID + "= ?");
            args.add(Integer.toString(query.getId()));
        }
        if(query.getFirstName()!=null){
            clauses.add(DbContract.Users.FIRSTNAME + " LIKE ?");
            args.add(query.getFirstName());
        }
        if(query.getLastName()!=null){
            clauses.add(DbContract.Users.LASTNAME+" LIKE ?");
            args.add(query.getLastName());
        }
        if(query.getUserName() !=null){
            clauses.add(DbContract.Users.USERNAME + " = ?");
            args.add(query.getUserName());
        }
        if(query.getUserType() !=null){
            clauses.add(DbContract.Users.USERTYPE + " = ?");
            args.add(String.valueOf(query.getUserType()));
        }
        if(query.getIncidentType() !=null){
            clauses.add(DbContract.ResponderDetails.INCIDENT_TYPE + "= ?");
            args.add(query.getIncidentType().name());
        }
        if(query.getStatus() !=null){
            clauses.add(DbContract.ResponderDetails.CALL_STATUS+ " = ?");
            args.add(query.getStatus().name());
        }

        //Build the SQL query using only the filters provided.
        StringBuilder sql = new StringBuilder(DbContract.Users.BASE_QUERY);
        if(!clauses.isEmpty()){
            sql.append(" WHERE ").append(String.join(" AND ", clauses));
        }

        //Apply the optional result limit.
        if(query.getLimit() !=null){
            sql.append(" LIMIT ?");
            args.add(String.valueOf(query.getLimit()));
        }

        //Execute the query and convert each matching row into a User object.
        try(Cursor cursor = db.query(sql.toString(), args.toArray(new String[0]))){
            if(cursor.moveToFirst()){
                do{
                    users.add(UserConverter.getUserFromCursor(cursor));
                }while(cursor.moveToNext());

            }
        }
        return users;
    }

    /**
     * Updates an existing user's information.
     * If the user is a first responder, their responder details are updated as well.
     *
     * @param user the user containing the updated information
     * @return the updated user, or null if no matching user exists
     */
    @Override
    public User update(User user) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = UserConverter.contentValuesFromUser(user);
        String whereClause = DbContract.Users.ID+ "= ?";
        String[] idArg = {String.valueOf(user.getId())};
        db.beginTransaction();
        try{

            //get users;
            int rows = db.update(DbContract.Users.TABLE, SQLiteDatabase.CONFLICT_NONE,
                    values,whereClause,idArg);
            if(rows ==0){
                return null;
            }

            //Get responderDetails if the users is a first Responder.
            if(user.getUserType().equals(UserType.FirstResponder)){
                ContentValues details = UserConverter.getResponderDetailsContentValues(user);
                whereClause = DbContract.ResponderDetails.USERID+ "= ?";
                idArg[0] = String.valueOf(user.getId());
                rows = db.update(DbContract.ResponderDetails.TABLE, SQLiteDatabase.CONFLICT_NONE,
                        details, whereClause, idArg);
            }
            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        return user;

    }



}
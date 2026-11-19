package com.example.emergencylink.persistence.real;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;
import java.util.ArrayList;
import java.util.List;
public class SQLUserRepository implements UserRepository {

    private final AppDatabaseHelper dbHelper;

    public SQLUserRepository(AppDatabaseHelper helper){this.dbHelper = helper;}


    @Override
    public User add(User user) {
        if(user ==null){
            throw new IllegalArgumentException("User must not be null");
        }
        int userId = -1;
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try{
            ContentValues userContentValues = getUserContentValues(user);
            userId = (int)db.insert(DbContract.Users.TABLE, SQLiteDatabase.CONFLICT_ABORT,userContentValues);

            //Assign ID from the database.
            user.setId(userId);
            ContentValues firstResponderDetailValues =null;
            if(user.getUserType().equals(UserType.FirstResponder)){
                firstResponderDetailValues = getResponderDetailsContentValues(user);
                db.insert(DbContract.ResponderDetails.TABLE,SQLiteDatabase.CONFLICT_ABORT,firstResponderDetailValues);
            }

            db.setTransactionSuccessful();
        }finally{
            db.endTransaction();
        }
        user.setId(userId);
        return user;
    }

    @Override
    public User getById(int id) {
        User result = null;
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        String userQuery = DbContract.Users.BASE_QUERY +
                " WHERE "+ DbContract.Users.ID + " = ?";
        try(Cursor cursor = db.query(userQuery, new String[]{String.valueOf(id)})){
            if(cursor.moveToFirst()){
                result = getUserFromContentValues(cursor);
            }
        }
        return result;
    }


    @Override
    public ArrayList<User> getAll() {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();
        String userQuery = DbContract.Users.BASE_QUERY;
        ArrayList<User> result = new ArrayList<>();
        //get users
        try(Cursor cursor = db.query(userQuery)){
            if(cursor.moveToFirst()){
                do{
                    User user = getUserFromContentValues(cursor);
                    result.add(user);
                }while(cursor.moveToNext());
            }
        }
        return result;
    }

    @Override
    public List<User> find(UserQuery query) {
        SupportSQLiteDatabase db = dbHelper.getReadableDatabase();
        List<String> clauses = new ArrayList<>();
        List<String> args = new ArrayList<>();
        ArrayList<User> users = new ArrayList<>();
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
        StringBuilder sql = new StringBuilder(DbContract.Users.BASE_QUERY);
        if(!clauses.isEmpty()){
            sql.append(" WHERE ").append(String.join(" AND ", clauses));
        }
        if(query.getLimit() !=null){
            sql.append(" LIMIT ?");
            args.add(String.valueOf(query.getLimit()));
        }

        try(Cursor cursor = db.query(sql.toString(), args.toArray(new String[0]))){
            if(cursor.moveToFirst()){
                do{
                    users.add(getUserFromContentValues(cursor));
                }while(cursor.moveToNext());

            }
        }
        return users;
    }

    @Override
    public User update(User user) {
        SupportSQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = getUserContentValues(user);
        String whereClause = DbContract.Users.ID + "= ?";
        String[] idArg = {String.valueOf(user.getId())};
        db.beginTransaction();
        try{
            int rows = db.update(DbContract.Users.TABLE, SQLiteDatabase.CONFLICT_NONE,
                    values,whereClause,idArg);
            if(rows ==0){
                return null;
            }

            if(user.getUserType().equals(UserType.FirstResponder)){
                ContentValues details = getResponderDetailsContentValues(user);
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
    //TODO Make sure we don't insert the USERID when creating a new User. Copy unit version of htis method.
    private ContentValues getUserContentValues(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.Users.FIRSTNAME, user.getFirstName());
        values.put(DbContract.Users.LASTNAME, user.getLastName());
        values.put(DbContract.Users.USERNAME, user.getUserName());
        values.put(DbContract.Users.USERTYPE, user.getUserType().name());
        return values;
    }

    private ContentValues getResponderDetailsContentValues(User user){
        ContentValues values = new ContentValues();
        values.put(DbContract.ResponderDetails.USERID,user.getId());
        values.put(DbContract.ResponderDetails.CALL_STATUS, user.getCallStatus().name());
        values.put(DbContract.ResponderDetails.INCIDENT_TYPE, user.getIncidentType().name());
        return values;
    }

    private User getUserFromContentValues(Cursor cursor) {
        UserType userType = UserType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.USERTYPE)));
        CallStatus status = null;
        IncidentType incidentType = null;
        if(userType.equals(UserType.FirstResponder)){
            status =CallStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.ResponderDetails.CALL_STATUS)));
            incidentType = IncidentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.ResponderDetails.INCIDENT_TYPE)));
        }
        return User.FromRecord(
                cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.Users.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.FIRSTNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.LASTNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.Users.USERNAME)),
                "",
                userType,
                status,
                incidentType
        );
    }
}

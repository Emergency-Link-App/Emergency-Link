package com.example.emergencylink.persistence.interfaces;

import java.util.List;

public interface Queryable<T,X> {

    /**
     * fetch a list of type T from its persistence layer based on a passed query
     * @param query to investigate
     * @return list of type T that matched the parameters in the query
     */
    List<T> find(X query);
}

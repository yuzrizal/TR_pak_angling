package siasat.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic DAO interface untuk operasi CRUD standar.
 *
 * @param <T>  tipe entity model
 * @param <ID> tipe primary key
 */
public interface GenericDao<T, ID> {

    boolean insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(ID id) throws SQLException;

    T findById(ID id) throws SQLException;

    List<T> findAll() throws SQLException;
}

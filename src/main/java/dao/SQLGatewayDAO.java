package dao;

import java.sql.*;

public class SQLGatewayDAO {

    public static String executeSQL(String sqlStatement) {
        if (sqlStatement == null || sqlStatement.trim().isEmpty()) {
            return "<p>Vui lòng nhập câu lệnh SQL.</p>";
        }

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        if (connection == null) {
            return "<p>Không thể kết nối đến Database. Kiểm tra lại context.xml hoặc Console.</p>";
        }

        Statement statement = null;
        ResultSet resultSet = null;
        String sqlResult = "";

        try {
            statement = connection.createStatement();
            String sql = sqlStatement.trim();

            if (sql.toLowerCase().startsWith("select")) {
                resultSet = statement.executeQuery(sql);
                sqlResult = SQLUtil.getHtmlTable(resultSet);
            } else {
                int i = statement.executeUpdate(sql);
                if (i == 0) {
                    sqlResult = "<p>The statement executed successfully.</p>";
                } else {
                    sqlResult = "<p>The statement executed successfully.<br>"
                            + i + " row(s) affected.</p>";
                }
            }
        } catch (SQLException e) {
            sqlResult = "<p>Error executing the SQL statement:<br>"
                    + e.getMessage() + "</p>";
        } finally {
            DBUtil.closeResultSet(resultSet);
            DBUtil.closeStatement(statement);
            pool.freeConnection(connection);
        }

        return sqlResult;
    }
}
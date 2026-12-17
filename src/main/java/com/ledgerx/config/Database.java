package com.ledgerx.config;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;

public final class Database {
    private final String url, user, password;
    public Database(String url, String user, String password) {
        this.url=url; this.user=user; this.password=password;
    }
    public static Database load() throws IOException {
        Properties p=new Properties(); Path file=Path.of("db.properties");
        if(Files.exists(file)) try(var in=Files.newInputStream(file)){p.load(in);}
        String u=setting(p,"LEDGERX_DB_URL","db.url","jdbc:mysql://localhost:3306/ledgerx");
        String name=setting(p,"LEDGERX_DB_USER","db.user","");
        String pass=setting(p,"LEDGERX_DB_PASSWORD","db.password","");
        if(name.isBlank()) throw new IOException("Set db.user in db.properties or LEDGERX_DB_USER.");
        return new Database(u,name,pass);
    }
    private static String setting(Properties p,String env,String key,String def){String v=System.getenv(env);return v==null?p.getProperty(key,def):v;}
    public Connection open() throws SQLException { return DriverManager.getConnection(url,user,password); }
    @FunctionalInterface public interface Work<T> { T run(Connection c) throws SQLException; }
    public <T> T transaction(Work<T> work) throws SQLException {
        try(Connection c=open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try { T result=work.run(c); c.commit(); return result; }
            catch(SQLException | RuntimeException e) {
                try {c.rollback();} catch(SQLException rollback){e.addSuppressed(rollback);}
                throw e;
            }
        }
    }
}

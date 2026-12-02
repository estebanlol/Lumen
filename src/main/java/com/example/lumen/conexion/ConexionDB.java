package com.example.lumen.conexion;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLDataException;
import java.sql.SQLException;

public class ConexionDB {

    private static String url ;
    private static String password ;
    private static String user;

    static{
        try {
            Dotenv loader = Dotenv.configure().filename("credential.env").load();
            url = loader.get("DB_URL");
            user = loader.get("DB_USER");
            password = loader.get("DB_PASSWORD");

        } catch (Exception e) {
            url = System.getenv("DB_URL");
            user = System.getenv("DB_USER");
            password = System.getenv("DB_PASSWORD");

            if(url == null || user == null || password == null){
                throw new IllegalArgumentException("Error en credenciales de systema");
            }
            e.printStackTrace();
        }
    }


    private static Connection getConexion() throws SQLException {

        return DriverManager.getConnection(url,user,password);

    }

    public static void probarConexion(){

        try {

            if(getConexion() == null){
                System.out.println("No hay conexion");
            }
            System.out.println("Conexion");

        }catch (SQLException e ){
            e.printStackTrace();
        }

    }



}

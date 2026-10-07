package co.edu.uniajc.vetcare.util;

import co.edu.uniajc.vetcare.dao.EspecieDAO;
import co.edu.uniajc.vetcare.modelo.Especie;
import java.sql.SQLException;

public class PruebaEspecieDAO {

    public static void main(String[] args) {
        EspecieDAO dao = new EspecieDAO();
        try {
            // CREATE
            Especie prueba = new Especie();
            prueba.setNombre("Especie de prueba");
            dao.insertar(prueba);
            System.out.println("Insertada con ID: " + prueba.getIdEspecie());

            // READ
            System.out.println("Listado: " + dao.listar());

            // UPDATE
            prueba.setNombre("Especie modificada");
            dao.actualizar(prueba);
            System.out.println("Buscar 'especie MODIFICADA': " + dao.buscarPorNombre("especie MODIFICADA"));

            // DELETE
            dao.eliminar(prueba.getIdEspecie());
            System.out.println("Después de eliminar: " + dao.listar());
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }
}
package co.eduges.aplicacion;

import co.eduges.modelo.Estudiante;
import co.eduges.persistencia.EstudianteDao;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

/** Entrada interactiva del módulo de estudiantes de Eduges Pro. */
public final class Principal {
  private final Scanner teclado = new Scanner(System.in);
  private final EstudianteDao estudiantes = new EstudianteDao();

  public static void main(String[] argumentos) {
    new Principal().ejecutar();
  }

  private void ejecutar() {
    try {
      estudiantes.inicializar();
    } catch (SQLException error) {
      System.err.println("No se pudo abrir la base de datos: " + error.getMessage());
      System.exit(1);
    }
    System.out.println("EDUGES PRO | Gestión de estudiantes | JDBC");
    boolean continuar = true;
    while (continuar && teclado.hasNextLine()) {
      System.out.println("\n1 Crear | 2 Listar | 3 Buscar | 4 Actualizar | 5 Eliminar | 0 Salir");
      String opcion = pedir("Opción");
      try {
        switch (opcion) {
          case "1" -> crear();
          case "2" -> listar();
          case "3" -> buscar();
          case "4" -> actualizar();
          case "5" -> eliminar();
          case "0" -> continuar = false;
          default -> System.out.println("Seleccione una opción de 0 a 5.");
        }
      } catch (IllegalArgumentException error) {
        System.out.println("Dato inválido: " + error.getMessage());
      } catch (SQLException error) {
        if ("23505".equals(error.getSQLState())) {
          System.out.println("El documento ya está registrado.");
        } else {
          System.out.println("Error de base de datos: " + error.getMessage());
        }
      } catch (java.util.NoSuchElementException error) {
        continuar = false;
      }
    }
  }

  private void crear() throws SQLException {
    Estudiante estudiante = leerDatos(0);
    long id = estudiantes.insertar(estudiante);
    System.out.println("Estudiante creado con ID " + id);
  }

  private void listar() throws SQLException {
    var lista = estudiantes.listar();
    if (lista.isEmpty()) {
      System.out.println("Todavía no hay estudiantes.");
    }
    lista.forEach(this::mostrar);
  }

  private void buscar() throws SQLException {
    var estudiante = estudiantes.buscar(pedirId());
    estudiante.ifPresentOrElse(this::mostrar,
        () -> System.out.println("Estudiante no encontrado."));
  }

  private void actualizar() throws SQLException {
    long id = pedirId();
    Optional<Estudiante> actual = estudiantes.buscar(id);
    if (actual.isEmpty()) {
      System.out.println("Estudiante no encontrado.");
      return;
    }
    mostrar(actual.get());
    boolean cambiado = estudiantes.actualizar(leerDatos(id));
    System.out.println(cambiado ? "Estudiante actualizado." : "Estudiante no encontrado.");
  }

  private void eliminar() throws SQLException {
    long id = pedirId();
    var actual = estudiantes.buscar(id);
    if (actual.isEmpty()) {
      System.out.println("Estudiante no encontrado.");
      return;
    }
    mostrar(actual.get());
    if ("SI".equalsIgnoreCase(pedir("Escriba SI para eliminar"))) {
      System.out.println(estudiantes.eliminar(id)
          ? "Estudiante eliminado." : "Estudiante no encontrado.");
    } else {
      System.out.println("Eliminación cancelada.");
    }
  }

  private Estudiante leerDatos(long id) {
    return new Estudiante(id, pedir("Documento"), pedir("Nombre completo"), pedir("Curso"));
  }

  private long pedirId() {
    long id = Long.parseLong(pedir("ID"));
    if (id <= 0) {
      throw new IllegalArgumentException("El ID debe ser positivo.");
    }
    return id;
  }

  private String pedir(String mensaje) {
    System.out.print(mensaje + ": ");
    return teclado.nextLine().strip();
  }

  private void mostrar(Estudiante estudiante) {
    System.out.printf("%d | %s | %s | %s%n", estudiante.id(),
        estudiante.documento(), estudiante.nombre(), estudiante.curso());
  }
}

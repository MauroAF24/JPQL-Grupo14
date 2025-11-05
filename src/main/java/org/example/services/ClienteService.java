package org.example.services;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entities.Cliente;
import org.example.repositories.ArticuloRepository;
import org.example.repositories.ClienteRepository;

import java.util.List;

public class ClienteService {

  public void listarClientes() {
    ClienteRepository repository = ClienteRepository.getInstance();
    List<Cliente> clientes = repository.findAll();
    mostrarClientes(clientes);
  }

  public void mostrarClienteConMasFacturas() {
    ClienteRepository repository = ClienteRepository.getInstance();
    List<Cliente> clientes = repository.getClienteConMasFacturas();
    mostrarClientes(clientes);
  }


  public void mostrarClientesConFacturas() {
    System.out.println("Clientes que tienen al menos una factura registrada:");
    System.out.println("-".repeat(30));


    EntityManagerFactory emf = null;
    EntityManager em = null;

    try {
      emf = Persistence.createEntityManagerFactory("example-unit");
      em = emf.createEntityManager();

      List<Cliente> clientes = em.createQuery(
                      "SELECT c FROM Cliente c WHERE EXISTS (" +
                              "SELECT f FROM Factura f WHERE f.cliente = c)",
                      Cliente.class)
              .getResultList();

      if (clientes.isEmpty()) {
        System.out.println("No hay clientes con facturas registradas.");
      } else {
        for (Cliente c : clientes) {
          System.out.println("• " + c.getRazonSocial() + " (CUIT: " + c.getCuit() + ")");
        }
      }

    } catch (Exception e) {
      System.err.println("Error en la consulta EXISTS: " + e.getMessage());
    } finally {
      if (em != null) em.close();
      if (emf != null) emf.close();
    }

    System.out.println("-".repeat(30));
  }

  public void cerrarConexion() {
    ArticuloRepository repository = ArticuloRepository.getInstance();
    repository.closeEntityManager();
  }

  private void mostrarClientes(List<Cliente> cliente) {
    System.out.println("-".repeat(30));
    for (Cliente c : cliente) {
      System.out.println("Cuit: " + c.getCuit());
      System.out.println("Razon social: " + c.getRazonSocial());
    }
    System.out.println("-".repeat(30));
  }
}




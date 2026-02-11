//Kreirati novi Java projekt koji će sadržavati tri perzistentne klase:
//        „Author” s varijablama „id” (Long), „name” (String), set objekata klase „Book” označenog s „@OneToMany” anotacijom i set objekata klase „Publisher” označenih s „@ManyToMany” anotacijom
//„Book” s varijablama „id” (Long), „title” (String) i „author” tipa „Author” označenog s „@ManyToOne” anotacijom
//„Publisher” s varijablama „id” (Long), „name” (String) i set objekata klase „Book”
//
//Kreirati odgovarajuću JPA konfiguraciju u datoteci „META-INF/persistence.xml”
//Kreirati klasu „JpaUtil” po uzoru na klasu „HibernateUtil” iz prošlih vježbi.
//Kreirati klasu s „main” metodom u kojoj će se pozivati metode za kreiranje po dva entiteta svih kreiranih klasa i spremiti ih.
//Napisati metodu koja će dohvaćati sve autore s njihovim knjigama te ih ispisati u konzolu.
//Napisati metodu za ažuriranje naslova knjiga.
//Napisati metodu za brisanje knjige.

package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.model.Author;
import org.example.model.Book;
import org.example.model.Publisher;
import org.example.util.JPAUtil;


import java.util.List;

public class Main {
    public static void main(String[] args) {
        dbInit();

        getAuthors();

        updateTitle(1L, "Novi naslov");

        deleteBook(2L);

        getAuthors();

        JPAUtil.shutdown();
    }

    private static void dbInit() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Book knjiga1 = new Book("Knjiga 1");
            knjiga1.setAuthor(new Author("Autor 1"));
            knjiga1.getPublishers().add(new Publisher("Izdavac 1"));
            em.persist(knjiga1);

            Book knjiga2 = new Book("Knjiga 2");
            knjiga2.setAuthor(new Author("Autor 2"));
            knjiga2.getPublishers().add(new Publisher("Izdavac 2"));
            em.persist(knjiga2);

            tx.commit();
        } catch (Exception  e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
        em.close();

    }

    private static void getAuthors() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            List<Author> autori = em.createQuery("SELECT a FROM Author a", Author.class).getResultList();
            System.out.println("Autori:");
            for (Author author : autori) {
                System.out.printf("Knjige autora %s:\r\n", author.getName());
                for (Book book : author.getBooks()) {
                    System.out.println(book.getTitle());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        em.close();

    }

    private static void updateTitle(Long id, String noviNaslov) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            em.createQuery("UPDATE Book b SET b.title = :noviNaslov WHERE b.id = :id").setParameter("noviNaslov", noviNaslov).setParameter("id", id).executeUpdate();

            tx.commit();
        } catch (Exception  e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
        em.close();
    }

    private static void deleteBook(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            em.createQuery("DELETE FROM Book b WHERE b.id = :id").setParameter("id", id).executeUpdate();

            tx.commit();
        } catch (Exception  e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
        em.close();
    }
}
package com.pme.ms_product.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pme.ms_product.config.JwtValidationFilter;
import com.pme.ms_product.entities.Category;
import com.pme.ms_product.services.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests du contrôleur des catégories
 * Ces tests vérifient que les endpoints de l'API des catégories fonctionnent correctement
 */
@WebMvcTest(CategoriesController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoriesControllerTest {

    @Autowired
    private MockMvc mockMvc; // Permet de simuler des appels HTTP

    @Autowired
    private ObjectMapper objectMapper; // Convertit les objets Java en JSON

    @MockBean
    private CategoryService categoryService; // Service simulé (mock)

    @MockBean
    private JwtValidationFilter jwtValidationFilter; // Mock du filtre JWT pour éviter les erreurs Spring Security

    private Category categorieTest;

    /**
     * Préparation des données avant chaque test
     * Cette méthode crée une catégorie de test qui sera utilisée dans tous les tests
     */
    @BeforeEach
    void setUp() {
        // Création d'une catégorie de test
        categorieTest = new Category();
        categorieTest.setId(1L);
        categorieTest.setName("Horreur");
        categorieTest.setDescription("Catégorie horreur");
    }

    /**
     * TEST 1 : Créer une nouvelle catégorie
     * Ce test envoie une requête POST pour créer une catégorie et vérifie qu'elle est bien créée
     */
    @Test
    void creerNouvelleCategorie() throws Exception {
        // On simule que le service crée la catégorie
        when(categoryService.createCategorie(any(Category.class))).thenReturn(categorieTest);

        // On envoie une requête POST avec les données de la catégorie
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categorieTest)))
                .andExpect(status().isCreated()) // On vérifie que le statut est 201 CREATED
                .andExpect(jsonPath("$.id").value(1)) // On vérifie l'ID
                .andExpect(jsonPath("$.name").value("Horreur")) // On vérifie le nom
                .andExpect(jsonPath("$.description").value("Catégorie horreur")); // On vérifie la description

        // On vérifie que le service a bien été appelé une fois
        verify(categoryService, times(1)).createCategorie(any(Category.class));
    }

    /**
     * TEST 2 : Récupérer toutes les catégories
     * Ce test appelle GET /api/categories et vérifie qu'il retourne la liste de toutes les catégories
     */
    @Test
    void recupererToutesLesCategories() throws Exception {
        // On crée une deuxième catégorie pour avoir une liste
        Category categorie2 = new Category();
        categorie2.setId(2L);
        categorie2.setName("Fantastique");
        categorie2.setDescription("Catégorie fantastique");

        // On simule que le service retourne 2 catégories
        List<Category> categories = Arrays.asList(categorieTest, categorie2);
        when(categoryService.getallCategories()).thenReturn(categories);

        // On fait un appel GET sur /api/categories
        // Note: Le contrôleur retourne List<CategoryResponse>, pas List<Category>
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk()) // Statut 200 OK
                .andExpect(jsonPath("$.length()").value(2)) // On vérifie qu'il y a 2 catégories
                .andExpect(jsonPath("$[0].name").value("Horreur")) // Première catégorie
                .andExpect(jsonPath("$[1].name").value("Fantastique")) // Deuxième catégorie
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    /**
     * TEST 3 : Récupérer une catégorie par son ID
     * Ce test appelle GET /api/categories/1 et vérifie qu'il retourne la bonne catégorie
     */
    @Test
    void recupererCategorieParId() throws Exception {
        // On simule que la catégorie avec l'ID 1 existe
        when(categoryService.getCategoriesbyId(1L)).thenReturn(Optional.of(categorieTest));

        // On fait un appel GET sur /api/categories/1
        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk()) // Statut 200 OK
                .andExpect(jsonPath("$.id").value(1)) // On vérifie l'ID
                .andExpect(jsonPath("$.name").value("Horreur")) // On vérifie le nom
                .andExpect(jsonPath("$.description").value("Catégorie horreur")); // On vérifie la description
    }

    /**
     * TEST 4 : Supprimer une catégorie
     * Ce test appelle DELETE /api/categories/1 et vérifie que la catégorie est bien supprimée
     */
    @Test
    void supprimerCategorie() throws Exception {
        // On simule que la catégorie existe
        when(categoryService.getCategoriesbyId(1L)).thenReturn(Optional.of(categorieTest));
        // On simule que la suppression retourne la catégorie supprimée
        when(categoryService.deleteCategory(any(Category.class))).thenReturn(categorieTest);

        // On fait un appel DELETE sur /api/categories/1
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent()); 

        // On vérifie que les services ont été appelés
        verify(categoryService, times(1)).getCategoriesbyId(1L);
        verify(categoryService, times(1)).deleteCategory(any(Category.class));
    }
}

package com.pme.ms_product.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pme.ms_product.config.JwtValidationFilter;
import com.pme.ms_product.entities.Category;
import com.pme.ms_product.entities.Product;
import com.pme.ms_product.request.ProductRequest;
import com.pme.ms_product.services.CategoryService;
import com.pme.ms_product.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests du contrôleur des produits
 * Ces tests vérifient que les endpoints de l'API fonctionnent correctement
 */
@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc; 

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private JwtValidationFilter jwtValidationFilter; // Mock du filtre JWT pour éviter les erreurs Spring Security

    private Product produitTest;
    private Category categorieTest;
    private ProductRequest requeteTest;

   
    @BeforeEach
    void setUp() {
        // Création d'une catégorie de test
        categorieTest = new Category();
        categorieTest.setId(1L);
        categorieTest.setName("Horreur");
        categorieTest.setDescription("Catégorie horreur");

        // Création d'un produit de test
        produitTest = new Product();
        produitTest.setId(1L);
        produitTest.setName("Masque Halloween");
        produitTest.setDescription("Masque effrayant");
        produitTest.setPrice(BigDecimal.valueOf(29.99));
        produitTest.setStock(50);
        produitTest.setCategory(categorieTest);

        // Création d'une requête de test
        requeteTest = new ProductRequest();
        requeteTest.setName("Masque Halloween");
        requeteTest.setDescription("Masque effrayant");
        requeteTest.setPrice(BigDecimal.valueOf(29.99));
        requeteTest.setStock(50);
        requeteTest.setCategoryId(1L);
    }

    /**
     * TEST 1 : Vérifier que l'endpoint de test fonctionne
     * Ce test appelle GET /api/products/test et vérifie qu'il retourne "Product Service OK"
     */
    @Test
    void testerEndpointSante() throws Exception {
        // On fait un appel GET sur /api/products/test
        mockMvc.perform(get("/api/products/test"))
                .andExpect(status().isOk()) // On vérifie que le statut HTTP est 200 OK
                .andExpect(jsonPath("$.message").value("Product Service OK")); // On vérifie le message
    }

    /**
     * TEST 2 : Créer un nouveau produit
     * Ce test envoie une requête POST pour créer un produit et vérifie qu'il est bien créé
     */
    @Test
    void creerNouveauProduit() throws Exception {
        // On simule que la catégorie existe
        when(categoryService.getCategoriesbyId(1L)).thenReturn(Optional.of(categorieTest));
        // On simule que le service crée le produit
        when(productService.createProduct(any(Product.class))).thenReturn(produitTest);

        // On envoie une requête POST avec les données du produit
        // Note: Le contrôleur retourne ProductResponse, pas Product
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requeteTest)))
                .andExpect(status().isCreated()) // On vérifie que le statut est 201 CREATED
                .andExpect(jsonPath("$.id").value(1)) // On vérifie l'ID du produit
                .andExpect(jsonPath("$.name").value("Masque Halloween")) // On vérifie le nom
                .andExpect(jsonPath("$.category.id").value(1)) // On vérifie la catégorie
                .andExpect(jsonPath("$.price").value(29.99)); // On vérifie le prix

        // On vérifie que le service a bien été appelé une fois
        verify(productService, times(1)).createProduct(any(Product.class));
    }

    /**
     * TEST 3 : Récupérer tous les produits
     * Ce test appelle GET /api/products et vérifie qu'il retourne la liste de tous les produits
     */
    @Test
    void recupererTousLesProduits() throws Exception {
        // On crée un deuxième produit pour avoir une liste
        Product produit2 = new Product();
        produit2.setId(2L);
        produit2.setName("Figurine Zombie");
        produit2.setDescription("Figurine effrayante");
        produit2.setPrice(BigDecimal.valueOf(15.99));
        produit2.setStock(30);
        produit2.setCategory(categorieTest);

        // On simule que le service retourne 2 produits
        List<Product> produits = Arrays.asList(produitTest, produit2);
        when(productService.getallProducts()).thenReturn(produits);

        // On fait un appel GET sur /api/products
        // Note: Le contrôleur retourne List<ProductResponse>, pas List<Product>
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk()) // Statut 200 OK
                .andExpect(jsonPath("$.length()").value(2)) // On vérifie qu'il y a 2 produits
                .andExpect(jsonPath("$[0].name").value("Masque Halloween")) // Premier produit
                .andExpect(jsonPath("$[1].name").value("Figurine Zombie")) // Deuxième produit
                .andExpect(jsonPath("$[0].category.name").value("Horreur")) // Catégorie du premier
                .andExpect(jsonPath("$[1].stock").value(30)); // Stock du deuxième
    }

    /**
     * TEST 4 : Récupérer un produit par son ID
     * Ce test appelle GET /api/products/1 et vérifie qu'il retourne le bon produit
     */
    @Test
    void recupererProduitParId() throws Exception {
        // On simule que le produit avec l'ID 1 existe
        when(productService.getProductsbyId(1L)).thenReturn(Optional.of(produitTest));

        // On fait un appel GET sur /api/products/1
        // Note: Le contrôleur retourne ProductResponse, pas Product
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk()) // Statut 200 OK
                .andExpect(jsonPath("$.id").value(1)) // On vérifie l'ID
                .andExpect(jsonPath("$.name").value("Masque Halloween")) // On vérifie le nom
                .andExpect(jsonPath("$.stock").value(50)) // On vérifie le stock
                .andExpect(jsonPath("$.category.name").value("Horreur")) // On vérifie la catégorie
                .andExpect(jsonPath("$.price").value(29.99)); // On vérifie le prix
    }
}

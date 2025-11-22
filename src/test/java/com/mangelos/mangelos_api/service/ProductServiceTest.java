package com.mangelos.mangelos_api.service;

import com.mangelos.mangelos_api.model.Product;
import com.mangelos.mangelos_api.repository.ProductRepository;
import com.mangelos.mangelos_api.service.ProductService;

import org.junit.jupiter.api.BeforeEach; // Para configurar datos antes de cada test
import org.junit.jupiter.api.Test; // Para marcar métodos como tests
import org.junit.jupiter.api.extension.ExtendWith; // Para activar Mockito
import org.mockito.InjectMocks; // Para inyectar los mocks en el servicio
import org.mockito.Mock; // Para crear un mock del repositorio
import org.mockito.junit.jupiter.MockitoExtension; // Extensión de Mockito para JUnit 5

import java.util.Arrays;
import java.util.Collections; // Para lista vacía
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*; // Para las aserciones (assertEquals, etc.)
import static org.mockito.Mockito.*; // Para when(), verify(), any(), times()

@ExtendWith(MockitoExtension.class) // Habilita las anotaciones de Mockito
class ProductServiceTest {

    @Mock // Crea una versión "falsa" (mock) del ProductRepository
    private ProductRepository productRepositoryMock;

    @InjectMocks // Crea una instancia real de ProductService e inyecta el mock de arriba
    private ProductService productService;

    // Variables para datos de prueba reutilizables
    private Product product1;
    private Product product2;
    private List<Product> productList;

    @BeforeEach // Este método se ejecuta antes de CADA test
    void setUp() {
        // Preparamos algunos datos de prueba
        product1 = new Product();
        product1.setId(1L);
        product1.setName("Test Product 1");
        product1.setPrice(10.0);
        product1.setStock(100);
        product1.setCategory("Cat A");

        product2 = new Product();
        product2.setId(2L);
        product2.setName("Test Product 2");
        product2.setPrice(20.0);
        product2.setStock(50);
        product2.setCategory("Cat B");
        
        productList = Arrays.asList(product1, product2);
    }

    // --- TEST 1: Probar getAllProducts cuando hay productos ---
    @Test
    void whenGetAllProducts_thenReturnProductList() {
        // Arrange (Configurar el mock)
        when(productRepositoryMock.findAll()).thenReturn(productList);

        // Act (Ejecutar el método a probar)
        List<Product> foundProducts = productService.getAllProducts();

        // Assert (Verificar el resultado)
        assertNotNull(foundProducts); 
        assertEquals(2, foundProducts.size()); 
        assertEquals("Test Product 1", foundProducts.get(0).getName()); 
        verify(productRepositoryMock, times(1)).findAll(); // Verifica que se llamó al repo 1 vez
    }
    
    // --- TEST 1.1: Probar getAllProducts cuando NO hay productos ---
    @Test
    void whenGetAllProducts_andNoProductsExist_thenReturnEmptyList() {
        // Arrange
        when(productRepositoryMock.findAll()).thenReturn(Collections.emptyList()); // Devuelve lista vacía

        // Act
        List<Product> foundProducts = productService.getAllProducts();

        // Assert
        assertNotNull(foundProducts);
        assertTrue(foundProducts.isEmpty()); // La lista debe estar vacía
        verify(productRepositoryMock, times(1)).findAll();
    }


    // --- TEST 2: Probar getProductById (cuando encuentra el producto) ---
    @Test
    void givenExistingProductId_whenGetProductById_thenReturnProductOptional() {
        // Arrange
        when(productRepositoryMock.findById(1L)).thenReturn(Optional.of(product1));

        // Act
        Optional<Product> foundProductOpt = productService.getProductById(1L);

        // Assert
        assertTrue(foundProductOpt.isPresent()); 
        assertEquals("Test Product 1", foundProductOpt.get().getName());
        verify(productRepositoryMock, times(1)).findById(1L);
    }

    // --- TEST 3: Probar getProductById (cuando NO encuentra el producto) ---
     @Test
    void givenNonExistentProductId_whenGetProductById_thenReturnEmptyOptional() {
        // Arrange
        when(productRepositoryMock.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Product> foundProductOpt = productService.getProductById(99L);

        // Assert
        assertFalse(foundProductOpt.isPresent()); 
        verify(productRepositoryMock, times(1)).findById(99L);
    }

    // --- TEST 4: Probar saveProduct (para crear un nuevo producto) ---
    @Test
    void givenNewProduct_whenSaveProduct_thenReturnSavedProductWithId() {
        // Arrange
        Product newProduct = new Product(); // Sin ID
        newProduct.setName("New Product");
        newProduct.setPrice(30.0);
        newProduct.setStock(20);

        // Configura el mock para simular la asignación de ID por la BD
        when(productRepositoryMock.save(any(Product.class))).thenAnswer(invocation -> {
             Product p = invocation.getArgument(0, Product.class); // Obtiene el producto pasado a save()
             if (p.getId() == null) { // Simula asignación de ID solo si es nuevo
                 p.setId(3L); 
             }
             return p; 
        });

        // Act
        Product savedProduct = productService.saveProduct(newProduct);

        // Assert
        assertNotNull(savedProduct.getId()); 
        assertEquals(3L, savedProduct.getId()); // Verifica el ID simulado
        assertEquals("New Product", savedProduct.getName());
        verify(productRepositoryMock, times(1)).save(newProduct); // Verifica que se llamó a save()
    }
    
     // --- TEST 5: Probar saveProduct (para actualizar un producto existente) ---
    @Test
    void givenExistingProduct_whenSaveProduct_thenReturnUpdatedProduct() {
        // Arrange
        // Simula que el producto con ID 1 ya existe y lo vamos a actualizar
        Product existingProduct = product1; // Reutilizamos product1
        existingProduct.setStock(150); // Cambiamos el stock
        
        // Cuando se llame a save con este producto, simplemente lo devuelve
        when(productRepositoryMock.save(existingProduct)).thenReturn(existingProduct);

        // Act
        Product updatedProduct = productService.saveProduct(existingProduct);

        // Assert
        assertNotNull(updatedProduct);
        assertEquals(1L, updatedProduct.getId()); // El ID no debe cambiar
        assertEquals(150, updatedProduct.getStock()); // Verifica el stock actualizado
        verify(productRepositoryMock, times(1)).save(existingProduct);
    }


    // --- TEST 6: Probar deleteProduct ---
    @Test
    void givenProductId_whenDeleteProduct_thenRepositoryDeleteByIdIsCalled() {
        // Arrange
        Long productIdToDelete = 1L;
        // No necesitamos 'when' para métodos void, solo verificaremos que se llame.
        // doNothing() es opcional aquí, Mockito lo hace por defecto para métodos void.
        // doNothing().when(productRepositoryMock).deleteById(productIdToDelete); 

        // Act
        productService.deleteProduct(productIdToDelete);

        // Assert
        // Verifica que el método deleteById() del repositorio fue llamado exactamente 1 vez con el ID correcto
        verify(productRepositoryMock, times(1)).deleteById(productIdToDelete);
    }
}
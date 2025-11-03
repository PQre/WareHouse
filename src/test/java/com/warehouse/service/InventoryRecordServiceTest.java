package com.warehouse.service;

import com.warehouse.dto.InventoryOperationRequest;
import com.warehouse.entity.InventoryRecord;
import com.warehouse.entity.Product;
import com.warehouse.entity.User;
import com.warehouse.entity.InventoryRecord.OperationType;
import com.warehouse.repository.InventoryRecordRepository;
import com.warehouse.repository.ProductRepository;
import com.warehouse.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InventoryRecordService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class InventoryRecordServiceTest {

    @Mock
    private InventoryRecordRepository inventoryRecordRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private InventoryRecordService inventoryRecordService;

    private InventoryRecord testRecord;
    private Product testProduct;
    private User testUser;
    private InventoryOperationRequest testRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setProductCode("P001");
        testProduct.setProductName("测试商品");
        testProduct.setCurrentStock(100);

        testRecord = new InventoryRecord();
        testRecord.setId(1L);
        testRecord.setProduct(testProduct);
        testRecord.setOperationType(OperationType.IN);
        testRecord.setQuantity(50);
        testRecord.setNotes("入库测试");
        testRecord.setOperator(testUser);
        testRecord.setOperationTime(LocalDateTime.now());

        testRequest = new InventoryOperationRequest();
        testRequest.setProductId(1L);
        testRequest.setOperationType(OperationType.IN);
        testRequest.setQuantity(30);
        testRequest.setNotes("测试入库");
    }

    @Test
    void testPerformInventoryOperation_InboundSuccess() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(inventoryRecordRepository.save(any(InventoryRecord.class))).thenReturn(testRecord);

        // When
        InventoryRecord result = inventoryRecordService.performInventoryOperation(testRequest, 1L);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(1L);
        verify(productService, times(1)).updateStock(1L, 30);
        verify(inventoryRecordRepository, times(1)).save(any(InventoryRecord.class));
    }

    @Test
    void testPerformInventoryOperation_OutboundSuccess() {
        // Given
        testRequest.setOperationType(OperationType.OUT);
        testRequest.setQuantity(20);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(inventoryRecordRepository.save(any(InventoryRecord.class))).thenReturn(testRecord);

        // When
        InventoryRecord result = inventoryRecordService.performInventoryOperation(testRequest, 1L);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(1L);
        verify(productService, times(1)).updateStock(1L, -20);
        verify(inventoryRecordRepository, times(1)).save(any(InventoryRecord.class));
    }

    @Test
    void testPerformInventoryOperation_ProductNotFound() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            inventoryRecordService.performInventoryOperation(testRequest, 1L);
        });
        verify(productRepository, times(1)).findById(1L);
        verify(userRepository, never()).findById(anyLong());
        verify(inventoryRecordRepository, never()).save(any());
    }

    @Test
    void testPerformInventoryOperation_UserNotFound() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            inventoryRecordService.performInventoryOperation(testRequest, 1L);
        });
        verify(productRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(1L);
        verify(inventoryRecordRepository, never()).save(any());
    }

    @Test
    void testPerformInventoryOperation_InvalidQuantity() {
        // Given
        testRequest.setQuantity(0);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            inventoryRecordService.performInventoryOperation(testRequest, 1L);
        });
        verify(inventoryRecordRepository, never()).save(any());
    }

    @Test
    void testPerformInventoryOperation_InsufficientStock() {
        // Given
        testRequest.setOperationType(OperationType.OUT);
        testRequest.setQuantity(150); // 超过当前库存100
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            inventoryRecordService.performInventoryOperation(testRequest, 1L);
        });
        verify(inventoryRecordRepository, never()).save(any());
    }

    @Test
    void testFindById() {
        // Given
        when(inventoryRecordRepository.findById(1L)).thenReturn(Optional.of(testRecord));

        // When
        Optional<InventoryRecord> result = inventoryRecordService.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRecord.getId(), result.get().getId());
        verify(inventoryRecordRepository, times(1)).findById(1L);
    }

    @Test
    void testFindAllRecords() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryRecord> records = Arrays.asList(testRecord);
        Page<InventoryRecord> page = new PageImpl<>(records, pageable, 1);
        when(inventoryRecordRepository.findAll(pageable)).thenReturn(page);

        // When
        Page<InventoryRecord> result = inventoryRecordService.findAllRecords(pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(testRecord.getId(), result.getContent().get(0).getId());
        verify(inventoryRecordRepository, times(1)).findAll(pageable);
    }

    @Test
    void testFindByProductId() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryRecord> records = Arrays.asList(testRecord);
        Page<InventoryRecord> page = new PageImpl<>(records, pageable, 1);
        when(inventoryRecordRepository.findByProductId(1L, pageable)).thenReturn(page);

        // When
        Page<InventoryRecord> result = inventoryRecordService.findByProductId(1L, pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(testRecord.getProduct().getId(), result.getContent().get(0).getProduct().getId());
        verify(inventoryRecordRepository, times(1)).findByProductId(1L, pageable);
    }

    @Test
    void testFindByOperationType() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryRecord> records = Arrays.asList(testRecord);
        Page<InventoryRecord> page = new PageImpl<>(records, pageable, 1);
        when(inventoryRecordRepository.findByOperationType(OperationType.IN, pageable)).thenReturn(page);

        // When
        Page<InventoryRecord> result = inventoryRecordService.findByOperationType(OperationType.IN, pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(OperationType.IN, result.getContent().get(0).getOperationType());
        verify(inventoryRecordRepository, times(1)).findByOperationType(OperationType.IN, pageable);
    }

    @Test
    void testFindByOperatorId() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryRecord> records = Arrays.asList(testRecord);
        Page<InventoryRecord> page = new PageImpl<>(records, pageable, 1);
        when(inventoryRecordRepository.findByOperatorId(1L, pageable)).thenReturn(page);

        // When
        Page<InventoryRecord> result = inventoryRecordService.findByOperatorId(1L, pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(testRecord.getOperator().getId(), result.getContent().get(0).getOperator().getId());
        verify(inventoryRecordRepository, times(1)).findByOperatorId(1L, pageable);
    }

    @Test
    void testFindByTimeRange() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryRecord> records = Arrays.asList(testRecord);
        Page<InventoryRecord> page = new PageImpl<>(records, pageable, 1);
        when(inventoryRecordRepository.findByOperationTimeBetween(startTime, endTime, pageable)).thenReturn(page);

        // When
        Page<InventoryRecord> result = inventoryRecordService.findByTimeRange(startTime, endTime, pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        verify(inventoryRecordRepository, times(1)).findByOperationTimeBetween(startTime, endTime, pageable);
    }

    @Test
    void testGetTotalInQuantity() {
        // Given
        when(inventoryRecordRepository.getTotalInQuantityByProductId(1L)).thenReturn(500L);

        // When
        Long result = inventoryRecordService.getTotalInQuantity(1L);

        // Then
        assertEquals(500L, result);
        verify(inventoryRecordRepository, times(1)).getTotalInQuantityByProductId(1L);
    }

    @Test
    void testGetTotalOutQuantity() {
        // Given
        when(inventoryRecordRepository.getTotalOutQuantityByProductId(1L)).thenReturn(200L);

        // When
        Long result = inventoryRecordService.getTotalOutQuantity(1L);

        // Then
        assertEquals(200L, result);
        verify(inventoryRecordRepository, times(1)).getTotalOutQuantityByProductId(1L);
    }

    @Test
    void testGetStatistics() {
        // Given
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        when(inventoryRecordRepository.count()).thenReturn(100L);
        when(inventoryRecordRepository.countTodayRecords(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(10L);
        when(inventoryRecordRepository.getTotalInQuantity()).thenReturn(1500L);
        when(inventoryRecordRepository.getTotalOutQuantity()).thenReturn(800L);

        // When
        InventoryRecordService.InventoryStatistics stats = inventoryRecordService.getStatistics();

        // Then
        assertEquals(100L, stats.getTotalRecords());
        assertEquals(10L, stats.getTodayRecords());
        assertEquals(1500L, stats.getTotalInQuantity());
        assertEquals(800L, stats.getTotalOutQuantity());
        verify(inventoryRecordRepository, times(1)).count();
        verify(inventoryRecordRepository, times(1)).countTodayRecords(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(inventoryRecordRepository, times(1)).getTotalInQuantity();
        verify(inventoryRecordRepository, times(1)).getTotalOutQuantity();
    }

    @Test
    void testGetOperatorStatistics() {
        // Given
        when(inventoryRecordRepository.countByOperatorId(1L)).thenReturn(50L);
        when(inventoryRecordRepository.getTotalInQuantityByOperatorId(1L)).thenReturn(300L);
        when(inventoryRecordRepository.getTotalOutQuantityByOperatorId(1L)).thenReturn(150L);

        // When
        InventoryRecordService.OperatorStatistics stats = inventoryRecordService.getOperatorStatistics(1L);

        // Then
        assertEquals(50L, stats.getTotalOperations());
        assertEquals(300L, stats.getTotalInQuantity());
        assertEquals(150L, stats.getTotalOutQuantity());
        verify(inventoryRecordRepository, times(1)).countByOperatorId(1L);
        verify(inventoryRecordRepository, times(1)).getTotalInQuantityByOperatorId(1L);
        verify(inventoryRecordRepository, times(1)).getTotalOutQuantityByOperatorId(1L);
    }
}
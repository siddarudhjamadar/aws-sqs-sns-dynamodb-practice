package com.aws.practice.service;

import com.aws.practice.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DynamoDbServiceTest {

    @Autowired
    private DynamoDbService dynamoDbService;

    @Autowired
    private DynamoDbClient dynamoDbClient;

    private User testUser;

    @BeforeEach
    void setUp() {
        dynamoDbService.createTable();
        testUser = User.builder()
                .userId(UUID.randomUUID().toString())
                .name("John Doe")
                .email("john@example.com")
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testPutItem() {
        assertDoesNotThrow(() -> dynamoDbService.putItem(testUser));
    }

    @Test
    void testGetItem() {
        dynamoDbService.putItem(testUser);
        User retrievedUser = dynamoDbService.getItem(testUser.getUserId());
        
        assertNotNull(retrievedUser);
        assertEquals(testUser.getUserId(), retrievedUser.getUserId());
        assertEquals(testUser.getName(), retrievedUser.getName());
        assertEquals(testUser.getEmail(), retrievedUser.getEmail());
    }

    @Test
    void testUpdateItem() {
        dynamoDbService.putItem(testUser);
        
        testUser.setName("Jane Doe");
        testUser.setStatus("inactive");
        dynamoDbService.updateItem(testUser);
        
        User updatedUser = dynamoDbService.getItem(testUser.getUserId());
        assertEquals("Jane Doe", updatedUser.getName());
        assertEquals("inactive", updatedUser.getStatus());
    }

    @Test
    void testDeleteItem() {
        dynamoDbService.putItem(testUser);
        dynamoDbService.deleteItem(testUser.getUserId());
        
        User deletedUser = dynamoDbService.getItem(testUser.getUserId());
        assertNull(deletedUser);
    }

}
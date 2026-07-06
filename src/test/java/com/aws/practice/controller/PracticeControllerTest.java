package com.aws.practice.controller;

import com.aws.practice.model.User;
import com.aws.practice.service.DynamoDbService;
import com.aws.practice.service.SnsService;
import com.aws.practice.service.SqsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import software.amazon.awssdk.services.sqs.model.Message;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PracticeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SqsService sqsService;

    @MockBean
    private SnsService snsService;

    @MockBean
    private DynamoDbService dynamoDbService;

    // SQS Tests
    @Test
    void testSendToSqs() throws Exception {
        mockMvc.perform(post("/api/practice/sqs/send")
                .param("message", "Test SQS Message"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Message sent to SQS"));

        verify(sqsService, times(1)).sendMessage("Test SQS Message");
    }

    @Test
    void testReceiveFromSqs() throws Exception {
        Message mockMessage = Message.builder()
                .body("Test Message Body")
                .receiptHandle("test-receipt-handle")
                .build();

        when(sqsService.receiveMessage()).thenReturn(mockMessage);

        mockMvc.perform(get("/api/practice/sqs/receive"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body").value("Test Message Body"))
                .andExpect(jsonPath("$.receiptHandle").value("test-receipt-handle"));

        verify(sqsService, times(1)).receiveMessage();
    }

    @Test
    void testDeleteFromSqs() throws Exception {
        mockMvc.perform(delete("/api/practice/sqs/delete")
                .param("receiptHandle", "test-handle"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Message deleted from SQS"));

        verify(sqsService, times(1)).deleteMessage("test-handle");
    }

    // SNS Tests
    @Test
    void testPublishToSns() throws Exception {
        when(snsService.publishMessage(anyString(), anyString()))
                .thenReturn("message-id-123");

        mockMvc.perform(post("/api/practice/sns/publish")
                .param("subject", "Test Subject")
                .param("message", "Test Message"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messageId").value("message-id-123"))
                .andExpect(jsonPath("$.status").value("Message published to SNS"));

        verify(snsService, times(1)).publishMessage("Test Subject", "Test Message");
    }

    @Test
    void testSubscribeToSns() throws Exception {
        when(snsService.subscribeToTopic(anyString(), anyString()))
                .thenReturn("arn:aws:sns:us-east-1:123456789012:practice-topic:subscription-id");

        mockMvc.perform(post("/api/practice/sns/subscribe")
                .param("protocol", "email")
                .param("endpoint", "test@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Subscribed to SNS topic"))
                .andExpect(jsonPath("$.subscriptionArn", 
                        containsString("arn:aws:sns")));

        verify(snsService, times(1)).subscribeToTopic("email", "test@example.com");
    }

    // DynamoDB Tests
    @Test
    void testCreateTable() throws Exception {
        mockMvc.perform(post("/api/practice/dynamodb/create-table"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Table creation initiated"));

        verify(dynamoDbService, times(1)).createTable();
    }

    @Test
    void testCreateUser() throws Exception {
        User user = User.builder()
                .name("John Doe")
                .email("john@example.com")
                .status("active")
                .build();

        String userJson = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/api/practice/dynamodb/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("User created"))
                .andExpect(jsonPath("$.userId").exists());

        verify(dynamoDbService, times(1)).putItem(any(User.class));
    }

    @Test
    void testGetUser() throws Exception {
        String userId = UUID.randomUUID().toString();
        User mockUser = User.builder()
                .userId(userId)
                .name("John Doe")
                .email("john@example.com")
                .status("active")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(dynamoDbService.getItem(userId)).thenReturn(mockUser);

        mockMvc.perform(get("/api/practice/dynamodb/user/{userId}", userId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(dynamoDbService, times(1)).getItem(userId);
    }

    @Test
    void testUpdateUser() throws Exception {
        String userId = UUID.randomUUID().toString();
        User user = User.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .status("inactive")
                .build();

        String userJson = objectMapper.writeValueAsString(user);

        mockMvc.perform(put("/api/practice/dynamodb/user/{userId}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("User updated"));

        verify(dynamoDbService, times(1)).updateItem(any(User.class));
    }

    @Test
    void testDeleteUser() throws Exception {
        String userId = UUID.randomUUID().toString();

        mockMvc.perform(delete("/api/practice/dynamodb/user/{userId}", userId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("User deleted"));

        verify(dynamoDbService, times(1)).deleteItem(userId);
    }

}
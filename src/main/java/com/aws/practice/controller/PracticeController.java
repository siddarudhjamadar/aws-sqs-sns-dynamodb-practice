package com.aws.practice.controller;

import com.aws.practice.model.User;
import com.aws.practice.service.DynamoDbService;
import com.aws.practice.service.SnsService;
import com.aws.practice.service.SqsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.sqs.model.Message;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    @Autowired
    private SqsService sqsService;

    @Autowired
    private SnsService snsService;

    @Autowired
    private DynamoDbService dynamoDbService;

    // SQS Endpoints
    @PostMapping("/sqs/send")
    public ResponseEntity<Map<String, String>> sendToSqs(@RequestParam String message) {
        sqsService.sendMessage(message);
        Map<String, String> response = new HashMap<>();
        response.put("status", "Message sent to SQS");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sqs/receive")
    public ResponseEntity<Map<String, String>> receiveFromSqs() {
        Message message = sqsService.receiveMessage();
        Map<String, String> response = new HashMap<>();
        if (message != null) {
            response.put("body", message.body());
            response.put("receiptHandle", message.receiptHandle());
        } else {
            response.put("status", "No messages");
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sqs/delete")
    public ResponseEntity<Map<String, String>> deleteFromSqs(@RequestParam String receiptHandle) {
        sqsService.deleteMessage(receiptHandle);
        Map<String, String> response = new HashMap<>();
        response.put("status", "Message deleted from SQS");
        return ResponseEntity.ok(response);
    }

    // SNS Endpoints
    @PostMapping("/sns/publish")
    public ResponseEntity<Map<String, String>> publishToSns(
            @RequestParam String subject,
            @RequestParam String message) {
        String messageId = snsService.publishMessage(subject, message);
        Map<String, String> response = new HashMap<>();
        response.put("messageId", messageId);
        response.put("status", "Message published to SNS");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sns/subscribe")
    public ResponseEntity<Map<String, String>> subscribeToSns(
            @RequestParam String protocol,
            @RequestParam String endpoint) {
        String subscriptionArn = snsService.subscribeToTopic(protocol, endpoint);
        Map<String, String> response = new HashMap<>();
        response.put("subscriptionArn", subscriptionArn);
        response.put("status", "Subscribed to SNS topic");
        return ResponseEntity.ok(response);
    }

    // DynamoDB Endpoints
    @PostMapping("/dynamodb/create-table")
    public ResponseEntity<Map<String, String>> createTable() {
        dynamoDbService.createTable();
        Map<String, String> response = new HashMap<>();
        response.put("status", "Table creation initiated");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/dynamodb/user")
    public ResponseEntity<Map<String, String>> createUser(@RequestBody User user) {
        user.setUserId(UUID.randomUUID().toString());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        dynamoDbService.putItem(user);
        Map<String, String> response = new HashMap<>();
        response.put("userId", user.getUserId());
        response.put("status", "User created");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dynamodb/user/{userId}")
    public ResponseEntity<User> getUser(@PathVariable String userId) {
        User user = dynamoDbService.getItem(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/dynamodb/user/{userId}")
    public ResponseEntity<Map<String, String>> updateUser(
            @PathVariable String userId,
            @RequestBody User user) {
        user.setUserId(userId);
        user.setUpdatedAt(LocalDateTime.now());
        dynamoDbService.updateItem(user);
        Map<String, String> response = new HashMap<>();
        response.put("status", "User updated");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/dynamodb/user/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable String userId) {
        dynamoDbService.deleteItem(userId);
        Map<String, String> response = new HashMap<>();
        response.put("status", "User deleted");
        return ResponseEntity.ok(response);
    }

}
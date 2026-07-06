package com.aws.practice.service;

import com.aws.practice.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

@Slf4j
@Service
public class DynamoDbService {

    @Autowired
    private DynamoDbClient dynamoDbClient;

    @Autowired
    private DynamoDbEnhancedClient enhancedClient;

    private static final String TABLE_NAME = "PracticeTable";

    public void createTable() {
        try {
            CreateTableRequest request = CreateTableRequest.builder()
                    .tableName(TABLE_NAME)
                    .keySchema(
                            KeySchemaElement.builder()
                                    .attributeName("userId")
                                    .keyType(KeyType.HASH)
                                    .build()
                    )
                    .attributeDefinitions(
                            AttributeDefinition.builder()
                                    .attributeName("userId")
                                    .attributeType(ScalarAttributeType.S)
                                    .build()
                    )
                    .billingMode(BillingMode.PAY_PER_REQUEST)
                    .build();

            dynamoDbClient.createTable(request);
            log.info("Table created successfully");

        } catch (ResourceInUseException e) {
            log.info("Table already exists");
        } catch (DynamoDbException e) {
            log.error("Error creating table", e);
        }
    }

    public void putItem(User user) {
        try {
            DynamoDbTable<User> table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(User.class));
            table.putItem(user);
            log.info("Item inserted successfully");

        } catch (DynamoDbException e) {
            log.error("Error inserting item", e);
        }
    }

    public User getItem(String userId) {
        try {
            DynamoDbTable<User> table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(User.class));
            return table.getItem(User.builder().userId(userId).build());

        } catch (DynamoDbException e) {
            log.error("Error retrieving item", e);
            return null;
        }
    }

    public void updateItem(User user) {
        try {
            DynamoDbTable<User> table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(User.class));
            table.updateItem(user);
            log.info("Item updated successfully");

        } catch (DynamoDbException e) {
            log.error("Error updating item", e);
        }
    }

    public void deleteItem(String userId) {
        try {
            DynamoDbTable<User> table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(User.class));
            table.deleteItem(User.builder().userId(userId).build());
            log.info("Item deleted successfully");

        } catch (DynamoDbException e) {
            log.error("Error deleting item", e);
        }
    }

}
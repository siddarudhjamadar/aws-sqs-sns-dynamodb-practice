package com.aws.practice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

@Slf4j
@Service
public class SqsService {

    @Autowired
    private SqsClient sqsClient;

    @Value("${sqs.queue.name}")
    private String queueName;

    private String queueUrl;

    public void sendMessage(String message) {
        try {
            if (queueUrl == null) {
                queueUrl = getQueueUrl();
            }

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(message)
                    .delaySeconds(0)
                    .build();

            SendMessageResponse result = sqsClient.sendMessage(request);
            log.info("Message sent. Status: {}, MessageId: {}", result.sdkHttpResponse().statusCode(), result.messageId());

        } catch (SqsException e) {
            log.error("Error sending message to SQS", e);
        }
    }

    public Message receiveMessage() {
        try {
            if (queueUrl == null) {
                queueUrl = getQueueUrl();
            }

            ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(1)
                    .waitTimeSeconds(20)
                    .build();

            ReceiveMessageResponse result = sqsClient.receiveMessage(request);

            if (!result.messages().isEmpty()) {
                return result.messages().get(0);
            }
        } catch (SqsException e) {
            log.error("Error receiving message from SQS", e);
        }
        return null;
    }

    public void deleteMessage(String receiptHandle) {
        try {
            if (queueUrl == null) {
                queueUrl = getQueueUrl();
            }

            DeleteMessageRequest request = DeleteMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .receiptHandle(receiptHandle)
                    .build();

            sqsClient.deleteMessage(request);
            log.info("Message deleted from queue");

        } catch (SqsException e) {
            log.error("Error deleting message from SQS", e);
        }
    }

    private String getQueueUrl() {
        try {
            GetQueueUrlRequest request = GetQueueUrlRequest.builder()
                    .queueName(queueName)
                    .build();

            GetQueueUrlResponse result = sqsClient.getQueueUrl(request);
            return result.queueUrl();

        } catch (SqsException e) {
            log.error("Error getting queue URL", e);
            throw new RuntimeException("Queue not found: " + queueName);
        }
    }

}
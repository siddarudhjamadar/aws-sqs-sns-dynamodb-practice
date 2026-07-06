package com.aws.practice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.*;

@Slf4j
@Service
public class SnsService {

    @Autowired
    private SnsClient snsClient;

    @Value("${sns.topic.name}")
    private String topicName;

    private String topicArn;

    public String publishMessage(String subject, String message) {
        try {
            if (topicArn == null) {
                topicArn = getTopicArn();
            }

            PublishRequest request = PublishRequest.builder()
                    .topicArn(topicArn)
                    .subject(subject)
                    .message(message)
                    .build();

            PublishResponse result = snsClient.publish(request);
            log.info("Message published. MessageId: {}", result.messageId());
            return result.messageId();

        } catch (SnsException e) {
            log.error("Error publishing message to SNS", e);
            throw new RuntimeException("Failed to publish message", e);
        }
    }

    public String subscribeToTopic(String protocol, String endpoint) {
        try {
            if (topicArn == null) {
                topicArn = getTopicArn();
            }

            SubscribeRequest request = SubscribeRequest.builder()
                    .topicArn(topicArn)
                    .protocol(protocol)
                    .endpoint(endpoint)
                    .build();

            SubscribeResponse result = snsClient.subscribe(request);
            log.info("Subscribed to topic. SubscriptionArn: {}", result.subscriptionArn());
            return result.subscriptionArn();

        } catch (SnsException e) {
            log.error("Error subscribing to SNS topic", e);
            throw new RuntimeException("Failed to subscribe", e);
        }
    }

    private String getTopicArn() {
        try {
            CreateTopicRequest request = CreateTopicRequest.builder()
                    .name(topicName)
                    .build();

            CreateTopicResponse result = snsClient.createTopic(request);
            return result.topicArn();

        } catch (SnsException e) {
            log.error("Error getting topic ARN", e);
            throw new RuntimeException("Failed to create/get topic", e);
        }
    }

}
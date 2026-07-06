# AWS SQS, SNS, DynamoDB Practice Project

This is a Spring Boot Maven project for practicing AWS services integration with SQS, SNS, and DynamoDB.

## Prerequisites

- Java 17+
- Maven 3.6+
- AWS Account with credentials configured
- Spring Boot 3.1.5

## Setup Instructions

### 1. AWS Credentials
Configure your AWS credentials in one of these ways:
- Environment variables: `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`
- AWS credentials file: `~/.aws/credentials`
- IAM Role (if running on EC2)

### 2. Create AWS Resources
```bash
# Create SQS Queue
aws sqs create-queue --queue-name practice-queue --region us-east-1

# Create SNS Topic
aws sns create-topic --name practice-topic --region us-east-1
```

### 3. Build and Run
```bash
mvn clean install
mvn spring-boot:run
```

## API Endpoints

### SQS Endpoints
- `POST /api/practice/sqs/send?message=your-message` - Send message to SQS
- `GET /api/practice/sqs/receive` - Receive message from SQS
- `DELETE /api/practice/sqs/delete?receiptHandle=xxx` - Delete message

### SNS Endpoints
- `POST /api/practice/sns/publish?subject=xxx&message=yyy` - Publish message
- `POST /api/practice/sns/subscribe?protocol=email&endpoint=email@example.com` - Subscribe to topic

### DynamoDB Endpoints
- `POST /api/practice/dynamodb/create-table` - Create table
- `POST /api/practice/dynamodb/user` - Create user
- `GET /api/practice/dynamodb/user/{userId}` - Get user
- `PUT /api/practice/dynamodb/user/{userId}` - Update user
- `DELETE /api/practice/dynamodb/user/{userId}` - Delete user

## Project Structure

```
aws-sqs-sns-dynamodb-practice
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/aws/practice/
│   │   │   ├── config/
│   │   │   │   └── AwsConfig.java
│   │   │   ├── controller/
│   │   │   │   └── PracticeController.java
│   │   │   ├── service/
│   │   │   │   ├── SqsService.java
│   │   │   │   ├── SnsService.java
│   │   │   │   └── DynamoDbService.java
│   │   │   ├── model/
│   │   │   │   └── User.java
│   │   │   └── Application.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       ├── java/com/aws/practice/
│       │   ├── controller/
│       │   │   └── PracticeControllerTest.java
│       │   └── service/
│       │       └── DynamoDbServiceTest.java
│       └── resources/
│           └── application.yml
├── README.md
└── TESTING_GUIDE.md
```

## Dependencies

### AWS SDK v2
- `software.amazon.awssdk:sqs:2.20.56`
- `software.amazon.awssdk:sns:2.20.56`
- `software.amazon.awssdk:dynamodb:2.20.56`
- `software.amazon.awssdk:dynamodb-enhanced:2.20.56`

### Spring Cloud AWS
- `io.awspring.cloud:spring-cloud-aws-starter-sqs:3.0.0`
- `io.awspring.cloud:spring-cloud-aws-starter-sns:3.0.0`
- `io.awspring.cloud:spring-cloud-aws-starter-dynamodb:3.0.0`

### Others
- Spring Boot Web, JPA
- Lombok
- Jackson
- Mockito (for testing)
- LocalStack Utils (for local testing)

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test
```bash
mvn test -Dtest=PracticeControllerTest
```

### Manual Testing with cURL

**Send SQS Message:**
```bash
curl -X POST "http://localhost:8080/api/practice/sqs/send?message=Hello%20SQS"
```

**Create User:**
```bash
curl -X POST "http://localhost:8080/api/practice/dynamodb/user" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","status":"active"}'
```

## Example Requests

### SQS
```bash
curl -X POST "http://localhost:8080/api/practice/sqs/send?message=TestMessage"
curl -X GET "http://localhost:8080/api/practice/sqs/receive"
```

### SNS
```bash
curl -X POST "http://localhost:8080/api/practice/sns/publish?subject=Test&message=Hello"
```

### DynamoDB
```bash
curl -X POST "http://localhost:8080/api/practice/dynamodb/user" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@test.com","status":"active"}'
```

## License

MIT
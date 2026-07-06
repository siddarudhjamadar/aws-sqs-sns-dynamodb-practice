# Testing Guide for AWS SQS, SNS, DynamoDB Practice Project

## Testing Methods

### 1. **Unit Tests with Mocks**

#### Run All Tests
```bash
mvn test
```

#### Run Specific Test Class
```bash
mvn test -Dtest=PracticeControllerTest
mvn test -Dtest=DynamoDbServiceTest
```

#### Run Specific Test Method
```bash
mvn test -Dtest=PracticeControllerTest#testSendToSqs
```

### 2. **Manual API Testing with cURL**

#### Prerequisites
- Start the application: `mvn spring-boot:run`
- AWS credentials configured
- SQS queue created: `practice-queue`
- SNS topic created: `practice-topic`

#### SQS Endpoints

**Send Message:**
```bash
curl -X POST "http://localhost:8080/api/practice/sqs/send?message=Hello%20SQS"
```

**Receive Message:**
```bash
curl -X GET "http://localhost:8080/api/practice/sqs/receive"
```

Response:
```json
{
  "body": "Hello SQS",
  "receiptHandle": "AQEB..."
}
```

**Delete Message:**
```bash
curl -X DELETE "http://localhost:8080/api/practice/sqs/delete?receiptHandle=AQEB..."
```

#### SNS Endpoints

**Publish Message:**
```bash
curl -X POST "http://localhost:8080/api/practice/sns/publish?subject=TestSubject&message=Test%20Message"
```

Response:
```json
{
  "messageId": "12345abc",
  "status": "Message published to SNS"
}
```

**Subscribe to Topic:**
```bash
curl -X POST "http://localhost:8080/api/practice/sns/subscribe?protocol=email&endpoint=test@example.com"
```

#### DynamoDB Endpoints

**Create Table:**
```bash
curl -X POST "http://localhost:8080/api/practice/dynamodb/create-table"
```

**Create User:**
```bash
curl -X POST "http://localhost:8080/api/practice/dynamodb/user" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "status": "active"
  }'
```

Response:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "User created"
}
```

**Get User:**
```bash
curl -X GET "http://localhost:8080/api/practice/dynamodb/user/550e8400-e29b-41d4-a716-446655440000"
```

**Update User:**
```bash
curl -X PUT "http://localhost:8080/api/practice/dynamodb/user/550e8400-e29b-41d4-a716-446655440000" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Doe",
    "email": "jane@example.com",
    "status": "inactive"
  }'
```

**Delete User:**
```bash
curl -X DELETE "http://localhost:8080/api/practice/dynamodb/user/550e8400-e29b-41d4-a716-446655440000"
```

### 3. **Postman Testing**

#### Import Collection
1. Create new Postman collection
2. Add requests with the following details:

**SQS Send Message**
- Method: POST
- URL: `http://localhost:8080/api/practice/sqs/send`
- Params: `message=Hello World`

**SNS Publish**
- Method: POST
- URL: `http://localhost:8080/api/practice/sns/publish`
- Params: `subject=Test`, `message=Hello SNS`

**DynamoDB Create User**
- Method: POST
- URL: `http://localhost:8080/api/practice/dynamodb/user`
- Body (raw JSON):
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "status": "active"
}
```

### 4. **LocalStack Testing (Local AWS Emulation)**

#### Setup LocalStack

**Install Docker Compose:**
Create `docker-compose.yml`:
```yaml
version: '3.8'

services:
  localstack:
    image: localstack/localstack:latest
    ports:
      - "4566:4566"
    environment:
      - SERVICES=sqs,sns,dynamodb
      - DEBUG=1
      - DATA_DIR=/tmp/localstack/data
      - DOCKER_HOST=unix:///var/run/docker.sock
    volumes:
      - "${TMPDIR:-/tmp}/localstack:/tmp/localstack"
      - "/var/run/docker.sock:/var/run/docker.sock"
```

**Start LocalStack:**
```bash
docker-compose up -d
```

**Create resources in LocalStack:**
```bash
aws sqs create-queue --queue-name practice-queue --endpoint-url http://localhost:4566 --region us-east-1
aws sns create-topic --name practice-topic --endpoint-url http://localhost:4566 --region us-east-1
```

### 5. **AWS CLI Testing**

#### Test SQS Directly
```bash
aws sqs send-message --queue-url https://sqs.us-east-1.amazonaws.com/123456789012/practice-queue --message-body "Test message"
aws sqs receive-message --queue-url https://sqs.us-east-1.amazonaws.com/123456789012/practice-queue
```

#### Test DynamoDB Directly
```bash
aws dynamodb put-item --table-name PracticeTable --item '{"userId": {"S": "user123"}, "name": {"S": "John"}}'
aws dynamodb get-item --table-name PracticeTable --key '{"userId": {"S": "user123"}}'
```

### 6. **Test Coverage Report**

```bash
mvn clean test jacoco:report
```

## Troubleshooting

### AWS Credentials Not Found
```bash
export AWS_ACCESS_KEY_ID=your_access_key
export AWS_SECRET_ACCESS_KEY=your_secret_key
export AWS_DEFAULT_REGION=us-east-1
```

### Queue/Topic Not Found
```bash
aws sqs list-queues
aws sns list-topics
aws dynamodb list-tables
```
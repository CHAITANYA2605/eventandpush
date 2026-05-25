# Event Engagement Platform — Monorepo

A full-stack event tracking and push notification platform built with Spring Boot microservices, a React/Vite frontend, and an Android SDK.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│  Android SDK  ──►  Main Backend  ──►  Ingestion Service         │
│                        │                     │                   │
│                   Push Backend          Kafka Topic              │
│                        │                     │                   │
│               SaaS Frontend         Processing Layer             │
│                                             │                   │
│                                   Kafka-to-ClickHouse            │
│                                             │                   │
│                                        ClickHouse                │
└─────────────────────────────────────────────────────────────────┘
```

## Services

| Service | Description | Individual Repo |
|---------|-------------|-----------------|
| [mainbackend/](mainbackend/) | SaaS control plane — companies, auth, API keys, billing, campaigns, analytics | *(this repo)* |
| [saas-frontend/](saas-frontend/) | React/Vite dashboard for the main backend | *(this repo)* |
| [ingestion/](ingestion/) | Event ingestion endpoint — receives batches and publishes to Kafka | [tracker_ingestion](https://github.com/CHAITANYA2605/tracker_ingestion) |
| [processing/](processing/) | Kafka consumer that processes and enriches raw events | [tracking_processing_layer](https://github.com/CHAITANYA2605/tracking_processing_layer) |
| [kafkatoclickhouse/](kafkatoclickhouse/) | Kafka consumer that writes processed events to ClickHouse | [tracker_kafka_receiver](https://github.com/CHAITANYA2605/tracker_kafka_receiver) |
| [pushbackend/](pushbackend/) | Push notification delivery service | [pushsdk_backend](https://github.com/CHAITANYA2605/pushsdk_backend) |
| [sdk/](sdk/) | Android SDK for event tracking and push | [androidsdkforTracking](https://github.com/CHAITANYA2605/androidsdkforTracking) |

## Quick Start

### Prerequisites
- Java 17+
- Node 18+
- Kafka, ClickHouse, PostgreSQL, MongoDB running locally

### Run all services

```bash
# Main backend (port 8080)
cd mainbackend && ./mvnw spring-boot:run

# Frontend (port 5173, proxies to 8080)
cd saas-frontend && npm install && npm run dev

# Ingestion service
cd ingestion && ./mvnw spring-boot:run

# Processing layer
cd processing && ./mvnw spring-boot:run

# Kafka → ClickHouse bridge
cd kafkatoclickhouse && ./mvnw spring-boot:run

# Push backend
cd pushbackend && ./mvnw spring-boot:run
```

## Data Flow

1. **Android SDK** sends event batches to **Main Backend** `/api/v1/events/track`
2. **Main Backend** forwards events (with `companyId`) to **Ingestion Service**
3. **Ingestion Service** publishes raw events to a Kafka topic
4. **Processing Layer** consumes, enriches, and republishes events
5. **Kafka-to-ClickHouse** consumes processed events and writes to ClickHouse
6. **Main Backend** runs tenant-scoped ClickHouse queries for the dashboard
7. **Push Backend** delivers push campaigns triggered via **Main Backend**

## Individual Repo Links

- https://github.com/CHAITANYA2605/tracker_ingestion
- https://github.com/CHAITANYA2605/tracking_processing_layer
- https://github.com/CHAITANYA2605/tracker_kafka_receiver
- https://github.com/CHAITANYA2605/pushsdk_backend
- https://github.com/CHAITANYA2605/androidsdkforTracking

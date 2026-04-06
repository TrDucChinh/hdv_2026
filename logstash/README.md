# Logstash

## Overview
Logstash là một log shipper để thu thập và gửi logs đến Elasticsearch.

## Cấu hình
- Folder `config` chứa các cấu hình cho Logstash.
- Folder `pipeline` chứa các pipeline cho Logstash.

## Pipeline
- Pipeline `logstash-kafka-input-output.conf` được sử dụng để thu thập logs từ Kafka và gửi đến Elasticsearch.

## Cấu hình
- Cấu hình `logstash.yml` để chỉ định các thư mục và file cấu hình.

## Setup
- Service được run từ `docker-compose.yml` trong thư mục hiện tại.
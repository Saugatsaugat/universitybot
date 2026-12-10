# AskTiger: University RAG Chatbot

A Retrieval-Augmented Generation (RAG) assistant that answers student questions using content crawled from university websites.

📝 [Read the write-up on Medium](https://saugatthapachhetri.medium.com/building-an-ai-university-assistant-using-rag-with-java-spring-boot-spring-ai-and-pgvector-0c1d47d0a3cc)

## Why

University information is scattered across admissions pages, department sites, calendars and notices. Keyword search often misses it when a student words a question differently. AskTiger searches by meaning and answers from the university’s own content.

## Features

- Crawls static pages with Jsoup and JavaScript-rendered pages with Selenium
- Normalizes URLs to avoid duplicate pages
- Cleans page text and stores embeddings in PostgreSQL with pgvector
- Retrieves context using Top-K similarity search with a threshold
- Generates answers through Spring AI and the OpenAI API
- Exposes REST APIs for crawling, ingestion and chat

## Architecture

```mermaid
flowchart LR
    W[University website] --> C[Crawler] --> I[Clean and embed] --> DB[(PostgreSQL + pgvector)]
    U[Student question] --> S[Similarity search]
    DB --> S --> P[Build prompt] --> L[OpenAI via Spring AI] --> A[Answer]
```

## Tech Stack

Java, Spring Boot, Spring AI, OpenAI API, PostgreSQL, pgvector, Selenium, Jsoup

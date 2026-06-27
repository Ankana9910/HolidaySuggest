# 🌍 Holiday Destination Suggestor

An AI-powered travel recommendation tool that suggests personalised holiday destinations based on your **location**, **preferred holiday type**, and **real-time weather data** — powered by the Anthropic API and MCP (Model Context Protocol).

---

## ✨ Features

- 🌤️ **Real-time weather integration** — fetches live weather data for your current or specified location
- 🏖️ **Holiday type preferences** — filter suggestions by beach, adventure, city break, cultural, nature, and more
- 🤖 **AI-powered recommendations** — Claude analyses your inputs and suggests tailored destinations
- 🗺️ **MCP server architecture** — modular, extensible design using Model Context Protocol

---


## 🏗️ Architecture

```
┌─────────────────────────────────────────────┐
│               User Interface                │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│           MCP Orchestration Layer           │
│                                             │
│  ┌─────────────────┐  ┌──────────────────┐  │
│  │  Weather MCP    │  │  Claude AI MCP   │  │
│  │  Server         │  │  Server          │  │
│  │                 │  │                  │  │
│  │ • Fetch weather │  │ • Process inputs │  │
│  │ • Location data │  │ • Generate recs  │  │
│  └─────────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| AI Model | [Anthropic Claude](https://www.anthropic.com) |
| Protocol | [Model Context Protocol (MCP)](https://modelcontextprotocol.io) |
| Weather Data | [National Weather Service API](https://api.weather.gov) |
| Runtime | Java / SpringBoot |

---

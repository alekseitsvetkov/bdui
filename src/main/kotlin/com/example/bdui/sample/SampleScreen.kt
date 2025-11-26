package com.example.bdui.sample

import androidx.compose.runtime.Composable
import com.example.bdui.compose.Bdui
import com.example.bdui.core.BduiJson

@Composable
fun SampleBduiScreen() {
    val document = BduiJson.parseDocument(SAMPLE_JSON)
    Bdui(document)
}

// Пример документа, который демонстрирует переменные, выражения и if-then-else.
private const val SAMPLE_JSON = """{
  "variables": {
    "primaryColor": "#FF5722",
    "isPremium": false,
    "userName": "Alex"
  },
  "root": {
    "type": "column",
    "props": {
      "padding": 16
    },
    "children": [
      {
        "type": "text",
        "id": "title",
        "props": {
          "text": "@{ \"Hello, \" + userName }",
          "textSize": 20,
          "visible": "@{ isPremium || userName != \"\" }"
        }
      },
      {
        "type": "text",
        "id": "subtitle",
        "props": {
          "text": {
            "if": "@{ isPremium }",
            "then": "Premium user",
            "else": "Free user"
          },
          "textSize": 14
        }
      },
      {
        "type": "row",
        "props": {
          "spacing": 8
        },
        "children": [
          {
            "type": "button",
            "id": "buyButton",
            "props": {
              "text": "Buy premium",
              "enabled": {
                "if": "@{ !isPremium }",
                "then": true,
                "else": false
              }
            }
          }
        ]
      }
    ]
  }
}
"""

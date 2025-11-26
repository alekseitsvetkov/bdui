package com.example.bdui.demo

/**
 * Sample JSON documents demonstrating various BDUI features.
 */
object SampleJsons {

    /**
     * Basic example with static values.
     */
    val BASIC = """
    {
      "variables": {},
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 12
        },
        "children": [
          {
            "type": "text",
            "id": "title",
            "props": {
              "text": "Welcome to BDUI",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "#1976D2"
            }
          },
          {
            "type": "text",
            "id": "subtitle",
            "props": {
              "text": "Backend-Driven UI Prototype",
              "textSize": 16,
              "textColor": "#666666"
            }
          },
          {
            "type": "spacer",
            "props": { "height": 16 }
          },
          {
            "type": "row",
            "props": {
              "spacing": 8,
              "horizontalArrangement": "center"
            },
            "children": [
              {
                "type": "button",
                "id": "btn1",
                "props": {
                  "text": "Action 1",
                  "actionId": "action_one"
                }
              },
              {
                "type": "button",
                "id": "btn2",
                "props": {
                  "text": "Action 2",
                  "actionId": "action_two"
                }
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example with dynamic expressions.
     */
    val EXPRESSIONS = """
    {
      "variables": {
        "userName": "Alex",
        "itemCount": 5,
        "isPremium": true,
        "discount": 20
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 12,
          "backgroundColor": "#F5F5F5"
        },
        "children": [
          {
            "type": "text",
            "id": "greeting",
            "props": {
              "text": "@{ \"Hello, \" + userName + \"!\" }",
              "textSize": 22,
              "fontWeight": "bold"
            }
          },
          {
            "type": "text",
            "id": "cart_info",
            "props": {
              "text": "@{ \"You have \" + itemCount + \" items in your cart\" }",
              "textSize": 16
            }
          },
          {
            "type": "text",
            "id": "premium_status",
            "props": {
              "text": "@{ \"Premium status: \" + isPremium }",
              "textSize": 14,
              "textColor": "#4CAF50"
            }
          },
          {
            "type": "text",
            "id": "discount_info",
            "props": {
              "text": "@{ \"Your discount: \" + discount + \"%\" }",
              "textSize": 14,
              "textColor": "#FF5722",
              "visible": "@{ isPremium }"
            }
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "button",
            "id": "checkout",
            "props": {
              "text": "@{ \"Checkout (\" + itemCount + \" items)\" }",
              "actionId": "checkout",
              "enabled": "@{ itemCount != 0 }"
            }
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example with if-then-else conditional values.
     */
    val CONDITIONAL = """
    {
      "variables": {
        "isPremium": true,
        "userName": "Guest",
        "notificationsEnabled": true,
        "darkMode": false
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 16
        },
        "children": [
          {
            "type": "text",
            "id": "welcome",
            "props": {
              "text": {
                "if": "@{ isPremium }",
                "then": "@{ \"Welcome back, \" + userName + \"! ⭐\" }",
                "else": "@{ \"Hello, \" + userName }"
              },
              "textSize": 20,
              "fontWeight": "bold"
            }
          },
          {
            "type": "text",
            "id": "status",
            "props": {
              "text": {
                "if": "@{ isPremium }",
                "then": "Premium Member",
                "else": "Free Account"
              },
              "textSize": 14,
              "textColor": {
                "if": "@{ isPremium }",
                "then": "#FFD700",
                "else": "#888888"
              }
            }
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#EEEEEE"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Settings",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ notificationsEnabled }",
                    "then": "✓ Notifications: ON",
                    "else": "✗ Notifications: OFF"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ darkMode }",
                    "then": "🌙 Dark Mode: ON",
                    "else": "☀️ Light Mode"
                  },
                  "textSize": 14
                }
              }
            ]
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "button",
            "id": "upgrade",
            "props": {
              "text": {
                "if": "@{ isPremium }",
                "then": "Manage Subscription",
                "else": "Upgrade to Premium"
              },
              "actionId": "subscription",
              "backgroundColor": {
                "if": "@{ isPremium }",
                "then": "#4CAF50",
                "else": "#FF5722"
              }
            }
          }
        ]
      }
    }
    """.trimIndent()
}



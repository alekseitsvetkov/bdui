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
     * Example with dynamic expressions including math and comparison operators.
     */
    val EXPRESSIONS = """
    {
      "variables": {
        "userName": "Alex",
        "itemCount": 5,
        "isPremium": true,
        "discount": 20,
        "price": 99.99,
        "quantity": 3,
        "age": 25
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
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🧮 Math Operators",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Price: $\" + price }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Quantity: \" + quantity }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Subtotal: $\" + (price * quantity) }",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Discount (\" + discount + \"%): -$\" + (price * quantity * discount / 100) }",
                  "textSize": 14,
                  "textColor": "#4CAF50",
                  "visible": "@{ isPremium }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Total: $\" + (price * quantity - price * quantity * discount / 100) }",
                  "textSize": 16,
                  "fontWeight": "bold",
                  "textColor": "#1976D2"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#FFF3E0"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📊 Comparison Operators",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Age: \" + age }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ age >= 18 }",
                    "then": "✅ Adult (age >= 18)",
                    "else": "👶 Minor (age < 18)"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ quantity > 2 }",
                    "then": "🎁 Bulk discount available! (qty > 2)",
                    "else": "Add more items for bulk discount"
                  },
                  "textSize": 14,
                  "textColor": {
                    "if": "@{ quantity > 2 }",
                    "then": "#4CAF50",
                    "else": "#999999"
                  }
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ price * quantity >= 200 }",
                    "then": "🚚 Free shipping! (total >= $200)",
                    "else": "@{ \"Add $\" + (200 - price * quantity) + \" more for free shipping\" }"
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
            "id": "checkout",
            "props": {
              "text": "@{ \"Checkout ($\" + (price * quantity) + \")\" }",
              "actionId": "checkout",
              "enabled": "@{ itemCount > 0 && quantity >= 1 }"
            }
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example with if-then-elseif-else conditional values.
     */
    val CONDITIONAL = """
    {
      "variables": {
        "isPremium": false,
        "userName": "Guest",
        "notificationsEnabled": true,
        "darkMode": false,
        "userRole": "member",
        "accountStatus": "active",
        "level": 15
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
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🔗 Elseif Chains",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ userRole == \"admin\" }",
                    "then": "👑 Administrator",
                    "elseif": [
                      { "if": "@{ userRole == \"moderator\" }", "then": "🛡️ Moderator" },
                      { "if": "@{ userRole == \"member\" }", "then": "👤 Member" }
                    ],
                    "else": "👻 Guest"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ accountStatus == \"active\" }",
                    "then": "✅ Account Active",
                    "elseif": [
                      { "if": "@{ accountStatus == \"suspended\" }", "then": "⚠️ Account Suspended" },
                      { "if": "@{ accountStatus == \"banned\" }", "then": "🚫 Account Banned" }
                    ],
                    "else": "❓ Unknown Status"
                  },
                  "textSize": 14,
                  "textColor": {
                    "if": "@{ accountStatus == \"active\" }",
                    "then": "#4CAF50",
                    "elseif": [
                      { "if": "@{ accountStatus == \"suspended\" }", "then": "#FF9800" },
                      { "if": "@{ accountStatus == \"banned\" }", "then": "#F44336" }
                    ],
                    "else": "#999999"
                  }
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ level >= 50 }",
                    "then": "🏆 Master (Level 50+)",
                    "elseif": [
                      { "if": "@{ level >= 30 }", "then": "⭐ Expert (Level 30+)" },
                      { "if": "@{ level >= 10 }", "then": "📈 Intermediate (Level 10+)" }
                    ],
                    "else": "🌱 Beginner"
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

    /**
     * Interactive example demonstrating reactive state updates and ternary operator.
     * Buttons can toggle variables and the UI updates automatically.
     */
    val INTERACTIVE = """
    {
      "variables": {
        "counter": 0,
        "isOn": false,
        "isPremium": false,
        "selectedColor": "red",
        "userName": "User",
        "score": 75,
        "temperature": 22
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
            "props": {
              "text": "🎮 Interactive Demo",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "#6750A4"
            }
          },
          {
            "type": "text",
            "props": {
              "text": "This demo shows reactive state updates",
              "textSize": 14,
              "textColor": "#666666"
            }
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#F0F0F0"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Toggle Switch",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ isOn }",
                    "then": "🟢 Status: ON",
                    "else": "🔴 Status: OFF"
                  },
                  "textSize": 18
                }
              },
              {
                "type": "button",
                "props": {
                  "text": {
                    "if": "@{ isOn }",
                    "then": "Turn OFF",
                    "else": "Turn ON"
                  },
                  "toggleVariable": "isOn",
                  "backgroundColor": {
                    "if": "@{ isOn }",
                    "then": "#F44336",
                    "else": "#4CAF50"
                  }
                }
              }
            ]
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#E8F5E9"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Premium Subscription",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ isPremium }",
                    "then": "⭐ You are a Premium member!",
                    "else": "📦 You are on the Free plan"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "button",
                "props": {
                  "text": {
                    "if": "@{ isPremium }",
                    "then": "Cancel Premium",
                    "else": "Upgrade to Premium"
                  },
                  "actionId": "subscription",
                  "backgroundColor": {
                    "if": "@{ isPremium }",
                    "then": "#FF9800",
                    "else": "#2196F3"
                  }
                }
              }
            ]
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#E8EAF6"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎯 Ternary Operator Examples",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Score: \" + score }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ score >= 90 ? \"Grade: A 🌟\" : score >= 70 ? \"Grade: B 👍\" : score >= 50 ? \"Grade: C\" : \"Grade: F 😢\" }",
                  "textSize": 16,
                  "fontWeight": "bold",
                  "textColor": "@{ score >= 70 ? \"#4CAF50\" : \"#F44336\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Temperature: \" + temperature + \"°C\" }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ temperature > 30 ? \"🔥 Hot!\" : temperature > 20 ? \"☀️ Nice\" : temperature > 10 ? \"🌤️ Cool\" : \"❄️ Cold\" }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Status: \" + (isOn ? \"Active\" : \"Inactive\") + \" | Plan: \" + (isPremium ? \"Premium\" : \"Free\") }",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          },
          {
            "type": "spacer",
            "props": { "height": 16 }
          },
          {
            "type": "text",
            "props": {
              "text": "👆 Tap buttons to see reactive updates!",
              "textSize": 12,
              "textColor": "#999999"
            }
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example demonstrating scoped variables.
     * Each component can define local variables that shadow parent variables.
     */
    val SCOPED = """
    {
      "variables": {
        "globalColor": "#6750A4",
        "globalName": "Global Scope",
        "sharedVar": "From Root"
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
            "props": {
              "text": "🌍 Scoped Variables Demo",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "@{ globalColor }"
            }
          },
          {
            "type": "text",
            "props": {
              "text": "@{ \"Root level: sharedVar = \" + sharedVar }",
              "textSize": 14
            }
          },
          {
            "type": "column",
            "variables": {
              "localTitle": "Card A",
              "localColor": "#E91E63",
              "sharedVar": "Shadowed in Card A"
            },
            "props": {
              "padding": 16,
              "spacing": 8,
              "backgroundColor": "#FCE4EC"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "@{ \"📦 \" + localTitle }",
                  "textSize": 18,
                  "fontWeight": "bold",
                  "textColor": "@{ localColor }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Local: localColor = \" + localColor }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Shadowed: sharedVar = \" + sharedVar }",
                  "textSize": 14,
                  "textColor": "#E91E63"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Parent access: globalName = \" + globalName }",
                  "textSize": 14
                }
              },
              {
                "type": "column",
                "variables": {
                  "nestedVar": "Deeply Nested",
                  "sharedVar": "Shadowed Again!"
                },
                "props": {
                  "padding": 12,
                  "spacing": 4,
                  "backgroundColor": "#F8BBD9"
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "🔸 Nested Scope",
                      "textSize": 14,
                      "fontWeight": "medium"
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "@{ \"nestedVar = \" + nestedVar }",
                      "textSize": 12
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "@{ \"sharedVar = \" + sharedVar }",
                      "textSize": 12,
                      "textColor": "#AD1457"
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "@{ \"Can still see: localTitle = \" + localTitle }",
                      "textSize": 12
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "variables": {
              "localTitle": "Card B",
              "localColor": "#2196F3",
              "itemPrice": 29.99,
              "itemCount": 3
            },
            "props": {
              "padding": 16,
              "spacing": 8,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "@{ \"📦 \" + localTitle }",
                  "textSize": 18,
                  "fontWeight": "bold",
                  "textColor": "@{ localColor }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Different local: localColor = \" + localColor }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Original: sharedVar = \" + sharedVar }",
                  "textSize": 14,
                  "textColor": "#1976D2"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Calculation: \" + itemCount + \" × $\" + itemPrice + \" = $\" + (itemCount * itemPrice) }",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              }
            ]
          },
          {
            "type": "text",
            "props": {
              "text": "@{ \"Back at root: sharedVar = \" + sharedVar }",
              "textSize": 14,
              "textColor": "#4CAF50"
            }
          },
          {
            "type": "spacer",
            "props": { "height": 8 }
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "backgroundColor": "#EEEEEE"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "💡 How Scoping Works:",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Children can access parent variables",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Local variables shadow parent variables",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Sibling scopes are isolated from each other",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example demonstrating animations.
     * Properties can be animated when they change.
     */
    val ANIMATED = """
    {
      "variables": {
        "isExpanded": false,
        "showMessage": true,
        "selectedColor": 0,
        "boxSize": 100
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
            "props": {
              "text": "✨ Animation Demo",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#F5F5F5"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎨 Color Animation",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "animated_box",
                "props": {
                  "width": 200,
                  "height": 60,
                  "backgroundColor": "@{ selectedColor == 0 ? \"#E91E63\" : selectedColor == 1 ? \"#2196F3\" : \"#4CAF50\" }",
                  "contentAlignment": "center"
                },
                "animations": {
                  "backgroundColor": { "duration": 500, "easing": "EASE_IN_OUT" }
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "@{ selectedColor == 0 ? \"Pink\" : selectedColor == 1 ? \"Blue\" : \"Green\" }",
                      "textSize": 16,
                      "textColor": "#FFFFFF",
                      "fontWeight": "bold"
                    }
                  }
                ]
              },
              {
                "type": "row",
                "props": {
                  "spacing": 8
                },
                "children": [
                  {
                    "type": "button",
                    "props": {
                      "text": "Pink",
                      "setVariable": "selectedColor",
                      "setVariableValue": 0,
                      "backgroundColor": "#E91E63"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Blue",
                      "setVariable": "selectedColor",
                      "setVariableValue": 1,
                      "backgroundColor": "#2196F3"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Green",
                      "setVariable": "selectedColor",
                      "setVariableValue": 2,
                      "backgroundColor": "#4CAF50"
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📐 Size Animation",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "animated_box",
                "props": {
                  "width": "@{ isExpanded ? 280 : 100 }",
                  "height": "@{ isExpanded ? 100 : 50 }",
                  "backgroundColor": "#1976D2",
                  "contentAlignment": "center"
                },
                "animations": {
                  "width": { "duration": 400, "easing": "EASE_OUT" },
                  "height": { "duration": 400, "easing": "EASE_OUT" }
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "@{ isExpanded ? \"Expanded!\" : \"Small\" }",
                      "textSize": 14,
                      "textColor": "#FFFFFF"
                    }
                  }
                ]
              },
              {
                "type": "button",
                "props": {
                  "text": "@{ isExpanded ? \"Shrink\" : \"Expand\" }",
                  "toggleVariable": "isExpanded"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#FFF3E0"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "👁️ Visibility Animation",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "This text fades in/out!",
                  "textSize": 18,
                  "textColor": "#E65100",
                  "visible": "@{ showMessage }"
                },
                "animations": {
                  "visible": { "enter": "FADE_IN", "exit": "FADE_OUT", "duration": 300 }
                }
              },
              {
                "type": "button",
                "props": {
                  "text": "@{ showMessage ? \"Hide\" : \"Show\" }",
                  "toggleVariable": "showMessage"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 16,
              "spacing": 12,
              "backgroundColor": "#E8F5E9"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🔄 Combined Animations",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "animated_box",
                "props": {
                  "width": "@{ isExpanded ? 250 : 150 }",
                  "height": 80,
                  "backgroundColor": "@{ isExpanded ? \"#4CAF50\" : \"#9E9E9E\" }",
                  "alpha": "@{ showMessage ? 1.0 : 0.3 }",
                  "contentAlignment": "center"
                },
                "animations": {
                  "width": { "duration": 300 },
                  "backgroundColor": { "duration": 300 },
                  "alpha": { "duration": 200 }
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Multi-animated!",
                      "textSize": 14,
                      "textColor": "#FFFFFF",
                      "fontWeight": "bold"
                    }
                  }
                ]
              },
              {
                "type": "text",
                "props": {
                  "text": "☝️ Toggle 'Expand' and 'Show/Hide' above!",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example demonstrating built-in functions.
     */
    val FUNCTIONS = """
    {
      "variables": {
        "userName": "john doe",
        "email": "john@example.com",
        "price": 49.99,
        "quantity": 3,
        "discount": 15,
        "message": "  Hello World  ",
        "searchQuery": "hello"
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
            "props": {
              "text": "🔧 Built-in Functions",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📝 String Functions",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Original: \\\"\" + userName + \"\\\"\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"upper(): \" + upper(userName) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"lower(): \" + lower(email) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"len(): \" + len(userName) + \" characters\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"trim(): \\\"\" + trim(message) + \"\\\"\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"contains(): email contains 'example' = \" + contains(email, \"example\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"startsWith(): \" + startsWith(email, \"john\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"substring(0, 4): \" + substring(userName, 0, 4) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"replace(): \" + replace(userName, \" \", \"_\") }"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#FFF3E0"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🔢 Math Functions",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Price: $\" + formatNumber(price, 2) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Total: $\" + formatNumber(price * quantity, 2) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"round(4.7): \" + round(4.7) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"floor(4.7): \" + floor(4.7) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"ceil(4.2): \" + ceil(4.2) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"abs(-42): \" + abs(-42) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"min(10, 5, 8): \" + min(10, 5, 8) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"max(10, 5, 8): \" + max(10, 5, 8) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"sqrt(16): \" + sqrt(16) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"pow(2, 8): \" + pow(2, 8) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"clamp(150, 0, 100): \" + clamp(150, 0, 100) }"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#E8F5E9"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎨 Formatting Functions",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ format(\"Hello, {0}!\", upper(userName)) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ format(\"Order: {0} x ${1} = ${2}\", quantity, formatNumber(price, 2), formatNumber(price * quantity, 2)) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Discount: \" + discount + \"% → Save $\" + formatNumber(price * quantity * discount / 100, 2) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"padStart: [\" + padStart(toString(quantity), 5, \"0\") + \"]\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"repeat: \" + repeat(\"⭐\", min(5, quantity)) }"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "padding": 12,
              "spacing": 8,
              "backgroundColor": "#FCE4EC"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🛠️ Utility Functions",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"if(quantity > 2, \\\"Bulk\\\", \\\"Regular\\\"): \" + if(quantity > 2, \"Bulk\", \"Regular\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"default(null, \\\"N/A\\\"): \" + default(\"\", \"N/A\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"concat(): \" + concat(\"Hello\", \" \", \"World\", \"!\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"indexOf(\\\"@\\\"): \" + indexOf(email, \"@\") }"
                }
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example demonstrating lazy lists with data binding.
     */
    val LISTS = """
    {
      "variables": {
        "users": [
          {"name": "Alice", "role": "Admin", "active": true},
          {"name": "Bob", "role": "User", "active": true},
          {"name": "Charlie", "role": "User", "active": false},
          {"name": "Diana", "role": "Moderator", "active": true},
          {"name": "Eve", "role": "User", "active": true}
        ],
        "products": [
          {"title": "MacBook Pro", "price": 1999.99, "stock": 5},
          {"title": "iPhone 15", "price": 999.99, "stock": 15},
          {"title": "AirPods Pro", "price": 249.99, "stock": 50},
          {"title": "iPad Air", "price": 599.99, "stock": 8},
          {"title": "Apple Watch", "price": 399.99, "stock": 20}
        ],
        "colors": ["#E91E63", "#2196F3", "#4CAF50", "#FF9800", "#9C27B0"]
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
            "props": {
              "text": "📋 Lazy Lists Demo",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "👥 Users (LazyColumn with objects)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_column",
                "props": {
                  "items": "@{ users }",
                  "spacing": 8,
                  "backgroundColor": "#F5F5F5",
                  "padding": 8,
                  "maxHeight": 250
                },
                "children": [
                  {
                    "type": "row",
                    "props": {
                      "padding": 12,
                      "backgroundColor": "@{ item.active ? \"#E8F5E9\" : \"#FFEBEE\" }",
                      "verticalAlignment": "center",
                      "horizontalArrangement": "spaceBetween"
                    },
                    "children": [
                      {
                        "type": "column",
                        "props": {
                          "spacing": 4
                        },
                        "children": [
                          {
                            "type": "text",
                            "props": {
                              "text": "@{ item.name }",
                              "textSize": 16,
                              "fontWeight": "bold"
                            }
                          },
                          {
                            "type": "text",
                            "props": {
                              "text": "@{ item.role }",
                              "textSize": 12,
                              "textColor": "#666666"
                            }
                          }
                        ]
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ item.active ? \"✅\" : \"❌\" }",
                          "textSize": 20
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🛒 Products (LazyRow)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_row",
                "props": {
                  "items": "@{ products }",
                  "spacing": 12,
                  "padding": 8
                },
                "children": [
                  {
                    "type": "column",
                    "props": {
                      "padding": 12,
                      "backgroundColor": "#E3F2FD",
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ item.title }",
                          "textSize": 14,
                          "fontWeight": "bold"
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ \"$\" + formatNumber(item.price, 2) }",
                          "textSize": 16,
                          "textColor": "#1976D2"
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ \"Stock: \" + item.stock }",
                          "textSize": 12,
                          "textColor": "@{ item.stock < 10 ? \"#F44336\" : \"#4CAF50\" }"
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎨 Colors (with index)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_row",
                "props": {
                  "items": "@{ colors }",
                  "spacing": 8,
                  "padding": 8
                },
                "children": [
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "@{ item }",
                      "padding": 16,
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ index + 1 }",
                          "textSize": 16,
                          "textColor": "#FFFFFF",
                          "fontWeight": "bold"
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📝 Static LazyColumn (children)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_column",
                "props": {
                  "spacing": 4,
                  "padding": 8,
                  "backgroundColor": "#FFF3E0",
                  "maxHeight": 150
                },
                "children": [
                  {
                    "type": "text",
                    "props": { "text": "Item 1 - Static child" }
                  },
                  {
                    "type": "text",
                    "props": { "text": "Item 2 - Static child" }
                  },
                  {
                    "type": "text",
                    "props": { "text": "Item 3 - Static child" }
                  },
                  {
                    "type": "button",
                    "props": { "text": "Static Button" }
                  }
                ]
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Example demonstrating Image component.
     */
    val IMAGES = """
    {
      "variables": {
        "selectedImage": 0,
        "showImage": true,
        "imageOpacity": 1.0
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
            "props": {
              "text": "🖼️ Image Component Demo",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📷 Basic Images",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 12,
                  "horizontalArrangement": "center"
                },
                "children": [
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 100,
                      "height": 75,
                      "contentScale": "crop",
                      "cornerRadius": 8
                    }
                  },
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 100,
                      "height": 75,
                      "contentScale": "crop",
                      "cornerRadius": 8
                    }
                  },
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 100,
                      "height": 75,
                      "contentScale": "crop",
                      "cornerRadius": 8
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎨 Content Scale Modes",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 8
                },
                "children": [
                  {
                    "type": "column",
                    "props": {
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "image",
                        "props": {
                          "src": "https://www.placebear.com/g/200/150",
                          "width": 80,
                          "height": 80,
                          "contentScale": "crop",
                          "cornerRadius": 4
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "crop",
                          "textSize": 10
                        }
                      }
                    ]
                  },
                  {
                    "type": "column",
                    "props": {
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "image",
                        "props": {
                          "src": "https://www.placebear.com/g/200/150",
                          "width": 80,
                          "height": 80,
                          "contentScale": "fit",
                          "cornerRadius": 4
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "fit",
                          "textSize": 10
                        }
                      }
                    ]
                  },
                  {
                    "type": "column",
                    "props": {
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "image",
                        "props": {
                          "src": "https://www.placebear.com/g/200/150",
                          "width": 80,
                          "height": 80,
                          "contentScale": "fillBounds",
                          "cornerRadius": 4
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "fillBounds",
                          "textSize": 10
                        }
                      }
                    ]
                  },
                  {
                    "type": "column",
                    "props": {
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "image",
                        "props": {
                          "src": "https://www.placebear.com/g/200/150",
                          "width": 80,
                          "height": 80,
                          "contentScale": "inside",
                          "cornerRadius": 4
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "inside",
                          "textSize": 10
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🔄 Dynamic Images",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "image",
                "props": {
                  "src": "@{ \"https://placebear.com/\" + (300 + selectedImage * 10) + \"/\" + (150 + selectedImage * 5) }",
                  "width": 300,
                  "height": 150,
                  "contentScale": "crop",
                  "cornerRadius": 12,
                  "visible": "@{ showImage }",
                  "alpha": "@{ imageOpacity }"
                },
                "animations": {
                  "alpha": { "duration": 300 }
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
                    "props": {
                      "text": "Prev",
                      "setVariable": "selectedImage",
                      "setVariableValue": "@{ max(0, selectedImage - 1) }"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Next",
                      "setVariable": "selectedImage",
                      "setVariableValue": "@{ selectedImage + 1 }"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "@{ showImage ? \"Hide\" : \"Show\" }",
                      "toggleVariable": "showImage"
                    }
                  }
                ]
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Image #\" + (selectedImage + 1) }",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "🎭 Corner Radius Variants",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 12,
                  "horizontalArrangement": "center"
                },
                "children": [
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 60,
                      "height": 60,
                      "contentScale": "crop",
                      "cornerRadius": 0
                    }
                  },
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 60,
                      "height": 60,
                      "contentScale": "crop",
                      "cornerRadius": 8
                    }
                  },
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 60,
                      "height": 60,
                      "contentScale": "crop",
                      "cornerRadius": 16
                    }
                  },
                  {
                    "type": "image",
                    "props": {
                      "src": "https://www.placebear.com/g/200/150",
                      "width": 60,
                      "height": 60,
                      "contentScale": "crop",
                      "cornerRadius": 30
                    }
                  }
                ]
              },
              {
                "type": "text",
                "props": {
                  "text": "0dp → 8dp → 16dp → 30dp (circle)",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "📋 Image Gallery (LazyRow)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_row",
                "props": {
                  "items": [
                    {"id": 1, "url": "https://www.placebear.com/g/200/150"},
                    {"id": 2, "url": "https://www.placebear.com/g/200/150"},
                    {"id": 3, "url": "https://www.placebear.com/g/200/150"},
                    {"id": 4, "url": "https://www.placebear.com/g/200/150"},
                    {"id": 5, "url": "https://www.placebear.com/g/200/150"},
                    {"id": 6, "url": "https://www.placebear.com/g/200/150"}
                  ],
                  "spacing": 8,
                  "padding": 4
                },
                "children": [
                  {
                    "type": "column",
                    "props": {
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "image",
                        "props": {
                          "src": "@{ item.url }",
                          "width": 120,
                          "height": 90,
                          "contentScale": "crop",
                          "cornerRadius": 8
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ \"Photo #\" + item.id }",
                          "textSize": 11,
                          "textColor": "#666666"
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()
}

package com.example.bdui.demo

object SampleJsons {

    /**
     * Пример с статическими значениями.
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
              "text": "BDUI",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "#1976D2"
            }
          },
          {
            "type": "text",
            "id": "subtitle",
            "props": {
              "text": "Прототип Backend-Driven UI",
              "textSize": 16,
              "textColor": "#666666"
            }
          },
          {
            "type": "spacer",
            "props": { "height": 4 }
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
                  "text": "Действие 1",
                  "actionId": "action_one"
                }
              },
              {
                "type": "button",
                "id": "btn2",
                "props": {
                  "text": "Действие 2",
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
     * Пример с динамическими выражениями: математические и сравнительные операторы.
     */
    val EXPRESSIONS = """
    {
      "variables": {
        "userName": "Алексей",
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
              "text": "@{ \"Привет, \" + userName + \"!\" }",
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
                  "text": "Математические операторы",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Цена: $\" + price }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Количество: \" + quantity }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Сумма: $\" + (price * quantity) }",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Скидка (\" + discount + \"%): -$\" + (price * quantity * discount / 100) }",
                  "textSize": 14,
                  "textColor": "#4CAF50",
                  "visible": "@{ isPremium }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Итого: $\" + (price * quantity - price * quantity * discount / 100) }",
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
                  "text": "Операторы сравнения",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Возраст: \" + age }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ age >= 18 }",
                    "then": "Совершеннолетний (возраст >= 18)",
                    "else": "Несовершеннолетний (возраст < 18)"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ quantity > 2 }",
                    "then": "Оптовая скидка доступна! (кол-во > 2)",
                    "else": "Добавьте больше для оптовой скидки"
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
                    "then": "Бесплатная доставка! (сумма >= $200)",
                    "else": "@{ \"Добавьте ещё $\" + (200 - price * quantity) + \" для бесплатной доставки\" }"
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
              "text": "@{ \"Оформить ($\" + (price * quantity) + \")\" }",
              "actionId": "checkout",
              "enabled": "@{ itemCount > 0 && quantity >= 1 }"
            }
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Пример с условными значениями if-then-elseif-else.
     */
    val CONDITIONAL = """
    {
      "variables": {
        "isPremium": false,
        "userName": "Гость",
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
          "spacing": 8
        },
        "children": [
          {
            "type": "text",
            "id": "welcome",
            "props": {
              "text": {
                "if": "@{ isPremium }",
                "then": "@{ \"С возвращением, \" + userName + \"!\" }",
                "else": "@{ \"Привет, \" + userName }"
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
                "then": "Премиум подписка",
                "else": "Бесплатный аккаунт"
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
                  "text": "Настройки",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ notificationsEnabled }",
                    "then": "Уведомления: вкл",
                    "else": "Уведомления: выкл"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ darkMode }",
                    "then": "Тёмная тема: ВКЛ",
                    "else": "Светлая тема"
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
                  "text": "🔗 Цепочки elseif",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ userRole == \"admin\" }",
                    "then": "Администратор",
                    "elseif": [
                      { "if": "@{ userRole == \"moderator\" }", "then": "Модератор" },
                      { "if": "@{ userRole == \"member\" }", "then": "Участник" }
                    ],
                    "else": "Гость"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ accountStatus == \"active\" }",
                    "then": "Аккаунт активен",
                    "elseif": [
                      { "if": "@{ accountStatus == \"suspended\" }", "then": "Аккаунт приостановлен" },
                      { "if": "@{ accountStatus == \"banned\" }", "then": "Аккаунт заблокирован" }
                    ],
                    "else": "Статус неизвестен"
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
                    "then": "Мастер (Уровень 50+)",
                    "elseif": [
                      { "if": "@{ level >= 30 }", "then": "Эксперт (Уровень 30+)" },
                      { "if": "@{ level >= 10 }", "then": "Средний (Уровень 10+)" }
                    ],
                    "else": "Новичок"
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
                "then": "Управление подпиской",
                "else": "Оформить Премиум"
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
     * Интерактивный пример: реактивные обновления состояния и тернарный оператор.
     * Кнопки переключают переменные, UI обновляется автоматически.
     */
    val INTERACTIVE = """
    {
      "variables": {
        "counter": 0,
        "isOn": false,
        "isPremium": false,
        "selectedColor": "red",
        "userName": "Пользователь",
        "score": 75,
        "temperature": 22
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 8
        },
        "children": [
          {
            "type": "text",
            "props": {
              "text": "Реактивность",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "#6750A4"
            }
          },
          {
            "type": "text",
            "props": {
              "text": "Демонстрация реактивных обновлений",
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
                  "text": "Переключатель",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ isOn }",
                    "then": "Статус: вкл",
                    "else": "Статус: выкл"
                  },
                  "textSize": 18
                }
              },
              {
                "type": "button",
                "props": {
                  "text": {
                    "if": "@{ isOn }",
                    "then": "Выключить",
                    "else": "Включить"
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
                  "text": "Премиум подписка",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": {
                    "if": "@{ isPremium }",
                    "then": "Вы Премиум пользователь!",
                    "else": "У вас бесплатный план"
                  },
                  "textSize": 14
                }
              },
              {
                "type": "button",
                "props": {
                  "text": {
                    "if": "@{ isPremium }",
                    "then": "Отменить Премиум",
                    "else": "Оформить Премиум"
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
                  "text": "Примеры тернарного оператора",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Баллы: \" + score }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ score >= 90 ? \"Оценка: 5\" : score >= 70 ? \"Оценка: 4\" : score >= 50 ? \"Оценка: 3\" : \"Оценка: 2\" }",
                  "textSize": 16,
                  "fontWeight": "bold",
                  "textColor": "@{ score >= 70 ? \"#4CAF50\" : \"#F44336\" }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Температура: \" + temperature + \"°C\" }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ temperature > 30 ? \"Жарко!\" : temperature > 20 ? \"Хорошо\" : temperature > 10 ? \"Прохладно\" : \"Холодно\" }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Статус: \" + (isOn ? \"Активен\" : \"Неактивен\") + \" | План: \" + (isPremium ? \"Премиум\" : \"Бесплатный\") }",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          },
          {
            "type": "spacer",
            "props": { "height": 16 }
          }
        ]
      }
    }
    """.trimIndent()

    /**
     * Пример со scoped-переменными.
     * Каждый компонент может определять локальные переменные, которые перекрывают родительские.
     */
    val SCOPED = """
    {
      "variables": {
        "globalColor": "#6750A4",
        "globalName": "Глобальная область",
        "sharedVar": "Из корня"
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
              "text": "Области видимости переменных",
              "textSize": 24,
              "fontWeight": "bold",
              "textColor": "@{ globalColor }"
            }
          },
          {
            "type": "text",
            "props": {
              "text": "@{ \"Корневой уровень: sharedVar = \" + sharedVar }",
              "textSize": 14
            }
          },
          {
            "type": "column",
            "variables": {
              "localTitle": "Карточка А",
              "localColor": "#E91E63",
              "sharedVar": "Перекрыто в Карточке А"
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
                  "text": "@{ \" \" + localTitle }",
                  "textSize": 18,
                  "fontWeight": "bold",
                  "textColor": "@{ localColor }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Локальная: localColor = \" + localColor }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Перекрыто: sharedVar = \" + sharedVar }",
                  "textSize": 14,
                  "textColor": "#E91E63"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Доступ к родителю: globalName = \" + globalName }",
                  "textSize": 14
                }
              },
              {
                "type": "column",
                "variables": {
                  "nestedVar": "Глубоко вложено",
                  "sharedVar": "Перекрыто снова!"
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
                      "text": "Вложенная область",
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
                      "text": "@{ \"Всё ещё видно: localTitle = \" + localTitle }",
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
              "localTitle": "Карточка Б",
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
                  "text": "@{ \" \" + localTitle }",
                  "textSize": 18,
                  "fontWeight": "bold",
                  "textColor": "@{ localColor }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Другая локальная: localColor = \" + localColor }",
                  "textSize": 14
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Оригинал: sharedVar = \" + sharedVar }",
                  "textSize": 14,
                  "textColor": "#1976D2"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Расчёт: \" + itemCount + \" × $\" + itemPrice + \" = $\" + (itemCount * itemPrice) }",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              }
            ]
          },
          {
            "type": "text",
            "props": {
              "text": "@{ \"Обратно в корень: sharedVar = \" + sharedVar }",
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
                  "text": "Как работают области видимости:",
                  "textSize": 14,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Дети имеют доступ к переменным родителя",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Локальные переменные перекрывают родительские",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "• Соседние области изолированы друг от друга",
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
     * Пример с анимациями.
     * Свойства могут анимироваться при изменении.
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
              "text": "Анимации",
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
                  "text": "Анимация цвета",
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
                      "text": "@{ selectedColor == 0 ? \"Розовый\" : selectedColor == 1 ? \"Синий\" : \"Зелёный\" }",
                      "textSize": 16,
                      "textColor": "#FFFFFF",
                      "fontWeight": "bold"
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
                    "type": "button",
                    "props": {
                      "text": "Розовый",
                      "setVariable": "selectedColor",
                      "setVariableValue": 0,
                      "backgroundColor": "#E91E63"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Синий",
                      "setVariable": "selectedColor",
                      "setVariableValue": 1,
                      "backgroundColor": "#2196F3"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Зелёный",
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
                  "text": "Анимация размера",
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
                      "text": "@{ isExpanded ? \"Развёрнуто!\" : \"Маленький\" }",
                      "textSize": 14,
                      "textColor": "#FFFFFF"
                    }
                  }
                ]
              },
              {
                "type": "button",
                "props": {
                  "text": "@{ isExpanded ? \"Свернуть\" : \"Развернуть\" }",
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
                  "text": "Анимация видимости",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "Этот текст плавно появляется/исчезает!",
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
                  "text": "@{ showMessage ? \"Скрыть\" : \"Показать\" }",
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
              "backgroundColor": "#E8EAF6"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Цикличные анимации",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "column",
                "props": {
                  "spacing": 16,
                  "horizontalArrangement": "spaceEvenly"
                },
                "children": [
                  {
                    "type": "column",
                    "props": {
                      "fillMaxWidth": false,
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "animated_box",
                        "props": {
                          "width": 180,
                          "height": 60,
                          "backgroundColor": "#E91E63",
                          "contentAlignment": "center"
                        },
                        "animations": {
                          "alpha": {
                            "infinite": {
                              "from": 0.3,
                              "to": 1.0,
                              "duration": 800,
                              "repeatMode": "REVERSE"
                            }
                          }
                        },
                        "children": [
                          {
                            "type": "text",
                            "props": {
                              "text": "Пульс",
                              "textSize": 24,
                              "textColor": "#FFFFFF"
                            }
                          }
                        ]
                      }
                    ]
                  },
                  {
                    "type": "column",
                    "props": {
                      "fillMaxWidth": false,
                      "spacing": 4,
                      "horizontalAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "width": 180,
                          "height": 60,
                          "contentAlignment": "center"
                        },
                        "children": [
                          {
                            "type": "animated_box",
                            "props": {
                              "backgroundColor": "#2196F3",
                              "contentAlignment": "center"
                            },
                            "animations": {
                              "width": {
                                "infinite": {
                                  "from": 90,
                                  "to": 180,
                                  "duration": 1000,
                                  "repeatMode": "REVERSE",
                                  "easing": "EASE_IN_OUT"
                                }
                              },
                              "height": {
                                "infinite": {
                                  "from": 60,
                                  "to": 60,
                                  "duration": 1000,
                                  "repeatMode": "REVERSE",
                                  "easing": "EASE_IN_OUT"
                                }
                              }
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
        ]
      }
    }
    """.trimIndent()

    /**
     * Пример со встроенными функциями.
     */
    val FUNCTIONS = """
    {
      "variables": {
        "userName": "иван иванов",
        "email": "ivan@example.com",
        "price": 49.99,
        "quantity": 3,
        "discount": 15,
        "message": "  Привет Мир  ",
        "searchQuery": "привет"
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
              "text": "Встроенные функции",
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
                  "text": "Строковые функции",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Оригинал: \\\"\" + userName + \"\\\"\" }"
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
                  "text": "@{ \"len(): \" + len(userName) + \" символов\" }"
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
                  "text": "@{ \"contains(): email содержит 'example' = \" + contains(email, \"example\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"startsWith(): \" + startsWith(email, \"ivan\") }"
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
                  "text": "Математические функции",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Цена: $\" + formatNumber(price, 2) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Итого: $\" + formatNumber(price * quantity, 2) }"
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
                  "text": "Функции форматирования",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ format(\"Привет, {0}!\", upper(userName)) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ format(\"Заказ: {0} x ${1} = ${2}\", quantity, formatNumber(price, 2), formatNumber(price * quantity, 2)) }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Скидка: \" + discount + \"% → Экономия $\" + formatNumber(price * quantity * discount / 100, 2) }"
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
                  "text": "Утилитарные функции",
                  "textSize": 16,
                  "fontWeight": "bold"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"if(quantity > 2, \\\"Опт\\\", \\\"Розница\\\"): \" + if(quantity > 2, \"Опт\", \"Розница\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"default(null, \\\"Н/Д\\\"): \" + default(\"\", \"Н/Д\") }"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"concat(): \" + concat(\"Привет\", \" \", \"Мир\", \"!\") }"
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
     * Пример с ленивыми списками и привязкой данных.
     */
    val LISTS = """
    {
      "variables": {
        "users": [
          {"name": "Алиса", "role": "Админ", "active": true},
          {"name": "Борис", "role": "Пользователь", "active": true},
          {"name": "Виктор", "role": "Пользователь", "active": false},
          {"name": "Дарья", "role": "Модератор", "active": true},
          {"name": "Елена", "role": "Пользователь", "active": true}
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
              "text": "Списки",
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
                  "text": "Пользователи (LazyColumn с объектами)",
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
                  "text": "Товары (LazyRow)",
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
                          "text": "@{ \"Остаток: \" + item.stock }",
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
                  "text": "Цвета (с индексом)",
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
                  "text": "Статичный LazyColumn (children)",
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
                    "props": { "text": "Элемент 1 - статичный child" }
                  },
                  {
                    "type": "text",
                    "props": { "text": "Элемент 2 - статичный child" }
                  },
                  {
                    "type": "text",
                    "props": { "text": "Элемент 3 - статичный child" }
                  },
                  {
                    "type": "button",
                    "props": { "text": "Статичная кнопка" }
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
     * Пример с компонентом Image.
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
              "text": "Изображение",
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
                  "text": "Базовые изображения",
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
                  "text": "Режимы масштабирования",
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
                      "fillMaxWidth": false,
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
                      "fillMaxWidth": false,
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
                      "fillMaxWidth": false,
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
                      "fillMaxWidth": false,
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
                  "text": "Варианты скругления углов",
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
                  "text": "0dp → 8dp → 16dp → 30dp (круг)",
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
                  "text": "Галерея изображений (LazyRow)",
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
                          "text": "@{ \"Фото #\" + item.id }",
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
    
    /**
     * Демо реактивных списков — добавление/удаление элементов.
     */
    val REACTIVE_LISTS = """
    {
      "variables": {
        "tasks": [
          {"id": 1, "title": "Купить продукты", "done": false},
          {"id": 2, "title": "Позвонить", "done": true},
          {"id": 3, "title": "Написать код", "done": false}
        ],
        "nextId": 4,
        "colors": ["#E91E63", "#2196F3", "#4CAF50"]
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
              "text": "Реактивные списки",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#F5F5F5"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Список задач",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "text",
                "props": {
                  "text": "@{ \"Всего: \" + len(tasks) + \" задач\" }",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              },
              {
                "type": "lazy_column",
                "props": {
                  "items": "@{ tasks }",
                  "spacing": 8,
                  "maxHeight": 200
                },
                "children": [
                  {
                    "type": "row",
                    "props": {
                      "padding": 12,
                      "backgroundColor": "@{ item.done ? \"#E8F5E9\" : \"#FFFFFF\" }",
                      "verticalAlignment": "center",
                      "horizontalArrangement": "spaceBetween"
                    },
                    "children": [
                      {
                        "type": "column",
                        "props": {
                          "fillMaxWidth": false,
                          "spacing": 2
                        },
                        "children": [
                          {
                            "type": "text",
                            "props": {
                              "text": "@{ item.title }",
                              "textSize": 14,
                              "fontWeight": "@{ item.done ? \"normal\" : \"medium\" }",
                              "textColor": "@{ item.done ? \"#888888\" : \"#000000\" }"
                            }
                          },
                          {
                            "type": "text",
                            "props": {
                              "text": "@{ item.done ? \"✓ Выполнено\" : \"В процессе\" }",
                              "textSize": 11,
                              "textColor": "@{ item.done ? \"#4CAF50\" : \"#FF9800\" }"
                            }
                          }
                        ]
                      },
                      {
                        "type": "button",
                        "props": {
                          "text": "✕",
                          "removeFromList": "tasks",
                          "removeIndex": "@{ index }",
                          "backgroundColor": "#F44336"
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
                    "type": "button",
                    "props": {
                      "text": "+ Задача",
                      "addToList": "tasks",
                      "addToListItem": {
                        "id": "@{ nextId }",
                        "title": "@{ \"Задача #\" + nextId }",
                        "done": false
                      },
                      "setVariable": "nextId",
                      "setVariableValue": "@{ nextId + 1 }",
                      "backgroundColor": "#4CAF50"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Удалить последнюю",
                      "removeLastFromList": "tasks",
                      "backgroundColor": "#FF9800"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "Очистить",
                      "clearList": "tasks",
                      "backgroundColor": "#F44336"
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Динамические цвета",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "lazy_row",
                "props": {
                  "items": "@{ colors }",
                  "spacing": 8,
                  "padding": 4
                },
                "children": [
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "@{ item }",
                      "padding": 16
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ index + 1 }",
                          "textColor": "#FFFFFF",
                          "fontWeight": "bold"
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
                    "type": "button",
                    "props": {
                      "text": "+ Красный",
                      "addToList": "colors",
                      "addToListItem": "#F44336"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "+ Синий",
                      "addToList": "colors",
                      "addToListItem": "#2196F3"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "−",
                      "removeLastFromList": "colors",
                      "backgroundColor": "#9E9E9E"
                    }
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
     * Демо кастомных компонентов — расширение без модификации библиотеки.
     */
    val CUSTOM_COMPONENTS = """
    {
      "variables": {
        "userName": "Иван Петров",
        "userRating": 4,
        "productRating": 3,
        "notificationCount": 5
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
              "text": "Кастомные компоненты",
              "textSize": 24,
              "fontWeight": "bold"
            }
          },
          {
            "type": "text",
            "props": {
              "text": "Компоненты зарегистрированы в приложении, не в библиотеке BDUI",
              "textSize": 12,
              "textColor": "#666666"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 12,
              "padding": 16,
              "backgroundColor": "#F5F5F5"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Аватар (avatar)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 12,
                  "verticalAlignment": "center"
                },
                "children": [
                  {
                    "type": "avatar",
                    "props": {
                      "name": "@{ userName }",
                      "size": 56,
                      "backgroundColor": "#6200EE"
                    }
                  },
                  {
                    "type": "column",
                    "props": {
                      "fillMaxWidth": false,
                      "spacing": 2
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ userName }",
                          "textSize": 16,
                          "fontWeight": "medium"
                        }
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "Пользователь",
                          "textSize": 12,
                          "textColor": "#888888"
                        }
                      }
                    ]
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
                    "type": "avatar",
                    "props": {
                      "name": "Анна Смирнова",
                      "size": 40,
                      "backgroundColor": "#E91E63"
                    }
                  },
                  {
                    "type": "avatar",
                    "props": {
                      "name": "Пётр",
                      "size": 40,
                      "backgroundColor": "#4CAF50"
                    }
                  },
                  {
                    "type": "avatar",
                    "props": {
                      "name": "М К",
                      "size": 40,
                      "backgroundColor": "#FF9800"
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "divider",
            "props": {
              "color": "#DDDDDD",
              "thickness": 1
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 12,
              "padding": 16,
              "backgroundColor": "#FFF8E1"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Рейтинг (rating_stars)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 8,
                  "verticalAlignment": "center"
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Рейтинг пользователя:"
                    }
                  },
                  {
                    "type": "rating_stars",
                    "props": {
                      "rating": "@{ userRating }",
                      "maxStars": 5,
                      "color": "#FFD700"
                    }
                  }
                ]
              },
              {
                "type": "row",
                "props": {
                  "spacing": 8,
                  "verticalAlignment": "center"
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Рейтинг товара:"
                    }
                  },
                  {
                    "type": "rating_stars",
                    "props": {
                      "rating": "@{ productRating }",
                      "maxStars": 5,
                      "color": "#FF5722"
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
                      "text": "+",
                      "setVariable": "userRating",
                      "setVariableValue": "@{ min(userRating + 1, 5) }",
                      "backgroundColor": "#4CAF50"
                    }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "−",
                      "setVariable": "userRating",
                      "setVariableValue": "@{ max(userRating - 1, 0) }",
                      "backgroundColor": "#F44336"
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "divider",
            "props": {
              "color": "#DDDDDD"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 12,
              "padding": 16,
              "backgroundColor": "#E8F5E9"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Бейдж (badge)",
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
                    "type": "badge",
                    "props": {
                      "text": "Новинка",
                      "color": "#E91E63"
                    }
                  },
                  {
                    "type": "badge",
                    "props": {
                      "text": "Хит продаж",
                      "color": "#FF9800"
                    }
                  },
                  {
                    "type": "badge",
                    "props": {
                      "text": "@{ notificationCount }",
                      "color": "#F44336"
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
                    "type": "badge",
                    "props": {
                      "text": "Premium",
                      "color": "#9C27B0",
                      "textColor": "#FFFFFF"
                    }
                  },
                  {
                    "type": "badge",
                    "props": {
                      "text": "Скидка 20%",
                      "color": "#4CAF50",
                      "textColor": "#FFFFFF"
                    }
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
     * Демо шаблонов — переиспользование блоков JSON без дублирования.
     */
    val TEMPLATES = """
    {
      "variables": {
        "users": [
          {"name": "Иван Петров", "role": "Разработчик", "level": 3},
          {"name": "Анна Смирнова", "role": "Дизайнер", "level": 5},
          {"name": "Пётр Сидоров", "role": "Менеджер", "level": 2}
        ],
        "products": [
          {"title": "Смартфон", "price": 29990, "discount": 15},
          {"title": "Наушники", "price": 4990, "discount": 0},
          {"title": "Ноутбук", "price": 79990, "discount": 10}
        ]
      },
      "templates": {
        "UserCard": {
          "type": "row",
          "props": {
            "padding": 12,
            "spacing": 12,
            "backgroundColor": "#F5F5F5",
            "verticalAlignment": "center"
          },
          "children": [
            {
              "type": "box",
              "props": {
                "width": 48,
                "height": 48,
                "backgroundColor": "@{ color }",
                "contentAlignment": "center"
              },
              "children": [
                {
                  "type": "text",
                  "props": {
                    "text": "@{ substring(name, 0, 1) }",
                    "textColor": "#FFFFFF",
                    "textSize": 20,
                    "fontWeight": "bold"
                  }
                }
              ]
            },
            {
              "type": "column",
              "props": {
                "fillMaxWidth": false,
                "spacing": 2
              },
              "children": [
                {
                  "type": "text",
                  "props": {
                    "text": "@{ name }",
                    "textSize": 16,
                    "fontWeight": "medium"
                  }
                },
                {
                  "type": "text",
                  "props": {
                    "text": "@{ role }",
                    "textSize": 12,
                    "textColor": "#666666"
                  }
                }
              ]
            },
            {
              "type": "spacer",
              "props": { "width": 8 }
            },
            {
              "type": "row",
              "props": { "spacing": 2 }
            }
          ]
        },
        "ProductCard": {
          "type": "column",
          "props": {
            "padding": 12,
            "spacing": 8,
            "backgroundColor": "#FFFFFF"
          },
          "children": [
            {
              "type": "text",
              "props": {
                "text": "@{ title }",
                "textSize": 16,
                "fontWeight": "medium"
              }
            },
            {
              "type": "row",
              "props": {
                "spacing": 8,
                "verticalAlignment": "center"
              },
              "children": [
                {
                  "type": "text",
                  "props": {
                    "text": "@{ format(\"{} ₽\", price) }",
                    "textSize": 18,
                    "fontWeight": "bold",
                    "textColor": "#2196F3"
                  }
                },
                {
                  "type": "text",
                  "props": {
                    "text": {
                      "if": "@{ discount > 0 }",
                      "then": "@{ \"-\" + discount + \"%\" }",
                      "else": ""
                    },
                    "textSize": 12,
                    "textColor": "#4CAF50",
                    "fontWeight": "bold"
                  }
                }
              ]
            }
          ]
        },
        "SectionHeader": {
          "type": "column",
          "props": {
            "spacing": 4,
            "padding": 8,
            "backgroundColor": "@{ bgColor }"
          },
          "children": [
            {
              "type": "text",
              "props": {
                "text": "@{ title }",
                "textSize": 18,
                "fontWeight": "bold"
              }
            },
            {
              "type": "text",
              "props": {
                "text": "@{ subtitle }",
                "textSize": 12,
                "textColor": "#666666"
              }
            }
          ]
        }
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 16
        },
        "children": [
          {
            "type": "template",
            "props": {
              "ref": "SectionHeader",
              "title": "Команда",
              "subtitle": "Наши специалисты",
              "bgColor": "#E3F2FD"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "template",
                "props": {
                  "ref": "UserCard",
                  "name": "Иван Петров",
                  "role": "Разработчик",
                  "color": "#6200EE"
                }
              },
              {
                "type": "template",
                "props": {
                  "ref": "UserCard",
                  "name": "Анна Смирнова",
                  "role": "Дизайнер",
                  "color": "#E91E63"
                }
              },
              {
                "type": "template",
                "props": {
                  "ref": "UserCard",
                  "name": "Пётр Сидоров",
                  "role": "Менеджер",
                  "color": "#4CAF50"
                }
              }
            ]
          },
          {
            "type": "template",
            "props": {
              "ref": "SectionHeader",
              "title": "Товары",
              "subtitle": "Популярные позиции",
              "bgColor": "#FFF8E1"
            }
          },
          {
            "type": "column",
            "props": {
              "spacing": 8
            },
            "children": [
              {
                "type": "template",
                "props": {
                  "ref": "ProductCard",
                  "title": "Смартфон Pro Max",
                  "price": 79990,
                  "discount": 15
                }
              },
              {
                "type": "template",
                "props": {
                  "ref": "ProductCard",
                  "title": "Беспроводные наушники",
                  "price": 12990,
                  "discount": 0
                }
              },
              {
                "type": "template",
                "props": {
                  "ref": "ProductCard",
                  "title": "Умные часы",
                  "price": 24990,
                  "discount": 20
                }
              }
            ]
          }
        ]
      }
    }
    """.trimIndent()
    
    /**
     * Демо scoped modifiers — align и weight внутри Box/Row/Column.
     */
    val SCOPED_MODIFIERS = """
    {
      "variables": {
        "showWeight": true
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 16,
          "spacing": 16
        },
        "children": [
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#E3F2FD"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Box + align",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "box",
                "props": {
                  "height": 120,
                  "fillMaxWidth": true,
                  "backgroundColor": "#BBDEFB"
                },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "topStart",
                      "align": "topStart",
                      "textSize": 10
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "topEnd",
                      "align": "topEnd",
                      "textSize": 10
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "center",
                      "align": "center",
                      "fontWeight": "bold"
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "bottomStart",
                      "align": "bottomStart",
                      "textSize": 10
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "bottomEnd",
                      "align": "bottomEnd",
                      "textSize": 10
                    }
                  }
                ]
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#FFF8E1"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Row + weight",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 4,
                  "backgroundColor": "#FFE082"
                },
                "children": [
                  {
                    "type": "box",
                    "props": {
                      "weight": 1,
                      "height": 50,
                      "backgroundColor": "#FF9800",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "1",
                          "textColor": "#FFFFFF",
                          "fontWeight": "bold"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "weight": 2,
                      "height": 50,
                      "backgroundColor": "#F57C00",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "2",
                          "textColor": "#FFFFFF",
                          "fontWeight": "bold"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "weight": 1,
                      "height": 50,
                      "backgroundColor": "#FF9800",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "1",
                          "textColor": "#FFFFFF",
                          "fontWeight": "bold"
                        }
                      }
                    ]
                  }
                ]
              },
              {
                "type": "text",
                "props": {
                  "text": "Соотношение: 1 : 2 : 1",
                  "textSize": 12,
                  "textColor": "#666666"
                }
              }
            ]
          },
          {
            "type": "column",
            "props": {
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#E8F5E9"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Row + align (вертикальное)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "row",
                "props": {
                  "spacing": 8,
                  "backgroundColor": "#C8E6C9"
                },
                "children": [
                  {
                    "type": "box",
                    "props": {
                      "width": 60,
                      "height": 80,
                      "backgroundColor": "#4CAF50",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "80",
                          "textColor": "#FFFFFF"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "width": 60,
                      "height": 40,
                      "align": "top",
                      "backgroundColor": "#81C784",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "top",
                          "textColor": "#FFFFFF",
                          "textSize": 10
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "width": 60,
                      "height": 40,
                      "align": "center",
                      "backgroundColor": "#66BB6A",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "center",
                          "textColor": "#FFFFFF",
                          "textSize": 10
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "width": 60,
                      "height": 40,
                      "align": "bottom",
                      "backgroundColor": "#43A047",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "bottom",
                          "textColor": "#FFFFFF",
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
              "spacing": 8,
              "padding": 12,
              "backgroundColor": "#F3E5F5"
            },
            "children": [
              {
                "type": "text",
                "props": {
                  "text": "Column + align (горизонтальное)",
                  "textSize": 16,
                  "fontWeight": "medium"
                }
              },
              {
                "type": "column",
                "props": {
                  "spacing": 4,
                  "backgroundColor": "#E1BEE7"
                },
                "children": [
                  {
                    "type": "box",
                    "props": {
                      "width": 100,
                      "height": 30,
                      "align": "start",
                      "backgroundColor": "#9C27B0",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "start",
                          "textColor": "#FFFFFF",
                          "textSize": 12
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "width": 100,
                      "height": 30,
                      "align": "center",
                      "backgroundColor": "#8E24AA",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "center",
                          "textColor": "#FFFFFF",
                          "textSize": 12
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "width": 100,
                      "height": 30,
                      "align": "end",
                      "backgroundColor": "#7B1FA2",
                      "contentAlignment": "center"
                    },
                    "children": [
                      {
                        "type": "text",
                        "props": {
                          "text": "end",
                          "textColor": "#FFFFFF",
                          "textSize": 12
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
    
    /**
     * Пример с Input-компонентами: text_field, checkbox, switch.
     */
    val INPUT_COMPONENTS = """
    {
      "variables": {
        "userName": "",
        "email": "",
        "password": "",
        "agreedToTerms": false,
        "subscribeNews": true,
        "darkMode": false,
        "notifications": true,
        "autoSave": false,
        "premium": false
      },
      "root": {
        "type": "column",
        "props": {
          "padding": 0,
          "spacing": 16,
          "backgroundColor": "#F8FAFC"
        },
        "children": [
          {
            "type": "box",
            "props": {
              "backgroundColor": "#FFFFFF",
              "padding": 20
            },
            "children": [
              {
                "type": "column",
                "props": { "spacing": 16 },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Создать аккаунт",
                      "textSize": 22,
                      "fontWeight": "bold",
                      "textColor": "#1E293B"
                    }
                  },
                  {
                    "type": "text",
                    "props": {
                      "text": "Заполните данные для регистрации",
                      "textSize": 14,
                      "textColor": "#64748B"
                    }
                  },
                  {
                    "type": "text_field",
                    "props": {
                      "value": "@{ userName }",
                      "onValueChange": "userName",
                      "label": "Имя пользователя",
                      "placeholder": "Введите имя"
                    }
                  },
                  {
                    "type": "text_field",
                    "props": {
                      "value": "@{ email }",
                      "onValueChange": "email",
                      "label": "Email",
                      "placeholder": "your@email.com",
                      "keyboardType": "email"
                    }
                  },
                  {
                    "type": "text_field",
                    "props": {
                      "value": "@{ password }",
                      "onValueChange": "password",
                      "label": "Пароль",
                      "placeholder": "Минимум 8 символов",
                      "keyboardType": "password"
                    }
                  },
                  {
                    "type": "spacer",
                    "props": { "height": 4 }
                  },
                  {
                    "type": "checkbox",
                    "props": {
                      "checked": "@{ agreedToTerms }",
                      "onCheckedChange": "agreedToTerms",
                      "label": "Принимаю условия использования",
                      "checkedColor": "#6366F1",
                      "uncheckedColor": "#94A3B8"
                    }
                  },
                  {
                    "type": "checkbox",
                    "props": {
                      "checked": "@{ subscribeNews }",
                      "onCheckedChange": "subscribeNews",
                      "label": "Получать новости и обновления",
                      "checkedColor": "#6366F1",
                      "uncheckedColor": "#94A3B8"
                    }
                  },
                  {
                    "type": "spacer",
                    "props": { "height": 8 }
                  },
                  {
                    "type": "button",
                    "props": {
                      "text": "@{ agreedToTerms && len(userName) > 2 && len(email) > 4 && len(password) > 5 ? \"Создать аккаунт\" : \"Заполните все поля\" }",
                      "enabled": "@{ agreedToTerms && len(userName) > 2 && len(email) > 4 && len(password) > 5 }",
                      "backgroundColor": "#6366F1",
                      "actionId": "register"
                    }
                  }
                ]
              }
            ]
          },
          
          {
            "type": "box",
            "props": {
              "backgroundColor": "#FFFFFF",
              "padding": 20
            },
            "children": [
              {
                "type": "column",
                "props": { "spacing": 12 },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Настройки",
                      "textSize": 18,
                      "fontWeight": "bold",
                      "textColor": "#1E293B"
                    }
                  },
                  {
                    "type": "spacer",
                    "props": { "height": 4 }
                  },
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "#F1F5F9",
                      "padding": 16
                    },
                    "children": [
                      {
                        "type": "switch",
                        "props": {
                          "checked": "@{ darkMode }",
                          "onCheckedChange": "darkMode",
                          "label": "Тёмная тема"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "#F1F5F9",
                      "padding": 16
                    },
                    "children": [
                      {
                        "type": "switch",
                        "props": {
                          "checked": "@{ notifications }",
                          "onCheckedChange": "notifications",
                          "label": "Уведомления"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "#F1F5F9",
                      "padding": 16
                    },
                    "children": [
                      {
                        "type": "switch",
                        "props": {
                          "checked": "@{ autoSave }",
                          "onCheckedChange": "autoSave",
                          "label": "Автосохранение"
                        }
                      }
                    ]
                  },
                  {
                    "type": "box",
                    "props": {
                      "backgroundColor": "@{ premium ? \"#EEF2FF\" : \"#F1F5F9\" }",
                      "padding": 16
                    },
                    "children": [
                      {
                        "type": "row",
                        "props": {
                          "verticalAlignment": "center",
                          "horizontalArrangement": "spaceBetween"
                        },
                        "children": [
                          {
                            "type": "column",
                            "props": { 
                              "spacing": 2,
                              "fillMaxWidth": false
                            },
                            "children": [
                              {
                                "type": "text",
                                "props": {
                                  "text": "Подписка",
                                  "fontWeight": "bold",
                                  "textColor": "@{ premium ? \"#6366F1\" : \"#1E293B\" }"
                                }
                              },
                              {
                                "type": "text",
                                "props": {
                                  "text": "Расширенные функции",
                                  "textSize": 12,
                                  "textColor": "#64748B"
                                }
                              }
                            ]
                          },
                          {
                            "type": "switch",
                            "props": {
                              "checked": "@{ premium }",
                              "onCheckedChange": "premium"
                            }
                          }
                        ]
                      }
                    ]
                  }
                ]
              }
            ]
          },
          
          {
            "type": "box",
            "props": {
              "backgroundColor": "#FFFFFF",
              "padding": 20
            },
            "children": [
              {
                "type": "column",
                "props": { "spacing": 12 },
                "children": [
                  {
                    "type": "text",
                    "props": {
                      "text": "Статус формы",
                      "textSize": 16,
                      "fontWeight": "bold",
                      "textColor": "#1E293B"
                    }
                  },
                  {
                    "type": "row",
                    "props": { "spacing": 10 },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "backgroundColor": "@{ len(userName) > 0 ? \"#10B981\" : \"#CBD5E1\" }",
                          "width": 10,
                          "height": 10
                        },
                        "children": []
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ len(userName) > 0 ? userName : \"Имя не указано\" }",
                          "textColor": "@{ len(userName) > 0 ? \"#1E293B\" : \"#94A3B8\" }"
                        }
                      }
                    ]
                  },
                  {
                    "type": "row",
                    "props": { "spacing": 10 },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "backgroundColor": "@{ len(email) > 4 ? \"#10B981\" : \"#CBD5E1\" }",
                          "width": 10,
                          "height": 10
                        },
                        "children": []
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ len(email) > 4 ? email : \"Email не указан\" }",
                          "textColor": "@{ len(email) > 4 ? \"#1E293B\" : \"#94A3B8\" }"
                        }
                      }
                    ]
                  },
                  {
                    "type": "row",
                    "props": { "spacing": 10 },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "backgroundColor": "@{ len(password) > 5 ? \"#10B981\" : \"#CBD5E1\" }",
                          "width": 10,
                          "height": 10
                        },
                        "children": []
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ len(password) > 5 ? repeat(\"•\", len(password)) : \"Пароль не указан\" }",
                          "textColor": "@{ len(password) > 5 ? \"#1E293B\" : \"#94A3B8\" }"
                        }
                      }
                    ]
                  },
                  {
                    "type": "row",
                    "props": { "spacing": 10 },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "backgroundColor": "@{ agreedToTerms ? \"#10B981\" : \"#EF4444\" }",
                          "width": 10,
                          "height": 10
                        },
                        "children": []
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ agreedToTerms ? \"Условия приняты\" : \"Требуется согласие\" }",
                          "textColor": "@{ agreedToTerms ? \"#1E293B\" : \"#EF4444\" }"
                        }
                      }
                    ]
                  },
                  {
                    "type": "spacer",
                    "props": { "height": 4 }
                  },
                  {
                    "type": "row",
                    "props": { "spacing": 10 },
                    "children": [
                      {
                        "type": "box",
                        "props": {
                          "backgroundColor": "@{ premium ? \"#6366F1\" : \"#CBD5E1\" }",
                          "width": 10,
                          "height": 10
                        },
                        "children": []
                      },
                      {
                        "type": "text",
                        "props": {
                          "text": "@{ premium ? \"Premium активен\" : \"Стандартный аккаунт\" }",
                          "textColor": "@{ premium ? \"#6366F1\" : \"#94A3B8\" }"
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

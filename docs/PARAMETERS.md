# Параметры компонентов `.dc`

Только первые две колонки после имени компонента допускают позиционную запись. Остальные поля передавайте по имени. Числовой `id` назначается автоматически.

| Обозначение | Обязательно передавать? |
| --- | --- |
| **`имя`** | Да |
| `имя` | Нет |
| `имя`★ | Зависит от других аргументов. Условия приведены под таблицей |
| — | Нет поля |

Например, `primary("ОК", "confirm")` и `primary(title="ОК", custom_id="confirm")` равнозначны. После первого именованного аргумента все остальные должны быть именованными. Повтор поля запрещён.

## Объявления

| Конструкция | Позиция | Имя | Обязательно передавать? |
| --- | --- | --- | --- |
| `message`, `modal` | После ключевого слова | Имя объявления, например `Feedback` | Да |
| `message`, `modal` | Без фиксированных позиций | Пользовательские параметры вида `name: String` | Нет, список задаёт автор |
| `modal` | Только по имени | `title` | Нет, по умолчанию совпадает с именем объявления |
| `modal` | Только по имени | `custom_id` | Нет, по умолчанию совпадает с именем объявления |

Вложенные элементы в `{ ... }` не занимают позиций. Требования к содержимому блоков и примеры есть в [иллюстрированном справочнике](REFERENCE.md).

## Разметка, текст и файлы

| Компонент | 1 | 2 | Имя 3 | Имя 4 | Имя 5 |
| --- | --- | --- | --- | --- | --- |
| `container` | `color` | `spoiler` | — | — | — |
| `action_row` | — | — | — | — | — |
| `section` | — | — | — | — | — |
| `text` | **`content`** | — | — | — | — |
| `separator` | `divider` | `spacing` | — | — | — |
| `thumbnail` | **`url`** | `description` | `spoiler` | `size` | — |
| `media_gallery` | — | — | — | — | — |
| `media` | **`url`** | `description` | `spoiler` | — | — |
| `file` | **`url`** | `spoiler` | — | — | — |
| `collapsible` | — | — | — | — | — |
| `item` | **`title`** | `description` | `expanded` | — | — |

## Кнопки и меню

| Компонент | 1 | 2 | Имя 3 | Имя 4 | Имя 5 | Имя 6 | Имя 7 | Имя 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `primary` | `title`★ | **`custom_id`** | `emoji`★ | `disabled` | — | — | — | — |
| `secondary` | `title`★ | **`custom_id`** | `emoji`★ | `disabled` | — | — | — | — |
| `success` | `title`★ | **`custom_id`** | `emoji`★ | `disabled` | — | — | — | — |
| `danger` | `title`★ | **`custom_id`** | `emoji`★ | `disabled` | — | — | — | — |
| `link` | `title`★ | **`url`** | `emoji`★ | `disabled` | — | — | — | — |
| `premium` | **`sku_id`** | `disabled` | — | — | — | — | — | — |
| `overflow_menu` | — | — | — | — | — | — | — | — |
| `group` | `title` | — | — | — | — | — | — | — |
| `menu_action_item` | **`title`** | `custom_id`★ | `style` | `description` | `url`★ | `emoji` | `disabled` | — |

- Для `primary`, `secondary`, `success` и `danger` обязателен `custom_id`. Поля `url` и `sku_id` запрещены.
- Для `link` обязателен `url`, запрещены `custom_id` и `sku_id`. Для всех кнопок, кроме `premium`, укажите хотя бы одно из полей `title` и `emoji`. Можно указать оба.
- Для `premium` обязателен `sku_id`, запрещены `title`, `emoji`, `custom_id` и `url`.
- У `menu_action_item` всегда обязателен `title`. При `style=LINK` обязателен `url` и запрещён `custom_id`. При `DEFAULT` и `DANGER` обязателен `custom_id` и запрещён `url`.

## Селекты в сообщении

| Компонент | 1 | 2 | Имя 3 | Имя 4 | Имя 5 | Имя 6 | Имя 7 | Имя 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `string_select` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `disabled` | — | — | — |
| `user_select` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `disabled` | `default_values` | — | — |
| `role_select` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `disabled` | `default_values` | — | — |
| `mentionable_select` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `disabled` | `default_values` | — | — |
| `channel_select` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `disabled` | `default_values` | `channel_types` | — |

## Селекты в модальном окне

| Компонент | 1 | 2 | Имя 3 | Имя 4 | Имя 5 | Имя 6 | Имя 7 | Имя 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `string_select` в `modal` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `required`★ | — | — | — |
| `user_select` в `modal` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `required`★ | `default_values` | — | — |
| `role_select` в `modal` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `required`★ | `default_values` | — | — |
| `mentionable_select` в `modal` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `required`★ | `default_values` | — | — |
| `channel_select` в `modal` | **`custom_id`** | `placeholder` | `min_values` | `max_values` | `required`★ | `default_values` | `channel_types` | — |

В колонке 5 у селектов в сообщении доступен только `disabled`, в модальном окне — только `required`. При `min_values=0` в модальном окне обязательно передать `required=false`. Это правило действует также для `file_upload` и `checkbox_group`.

## Поля формы и варианты выбора

| Компонент | 1 | 2 | Имя 3 | Имя 4 | Имя 5 | Имя 6 | Имя 7 | Имя 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `label` | **`title`** | `description` | — | — | — | — | — | — |
| `short` | **`custom_id`** | `placeholder` | `value` | `min_length` | `max_length` | `required` | — | — |
| `paragraph` | **`custom_id`** | `placeholder` | `value` | `min_length` | `max_length` | `required` | — | — |
| `file_upload` | **`custom_id`** | `min_values` | `max_values` | `required`★ | `file_types` | — | — | — |
| `radio_group` | **`custom_id`** | `required` | — | — | — | — | — | — |
| `checkbox_group` | **`custom_id`** | `required`★ | `min_values` | `max_values` | — | — | — | — |
| `checkbox` | **`custom_id`** | `default` | — | — | — | — | — | — |
| `color_picker` | **`custom_id`** | `default` | `required` | — | — | — | — | — |
| `option` в `string_select` | **`title`** | **`value`** | `description` | `default` | `emoji` | — | — | — |
| `option` в `radio_group` | **`title`** | **`value`** | `description` | `default` | — | — | — | — |
| `option` в `checkbox_group` | **`title`** | **`value`** | `description` | `default` | — | — | — | — |

При `min_values=0` у `file_upload` и `checkbox_group` обязательно передать `required=false`. Само имя `required` обозначает требование заполнить поле формы.

Порядок параметров задан в [Schema.java](../src/main/java/dev/ynovka/dc/Schema.java), проверки обязательности — в [Evaluator.java](../src/main/java/dev/ynovka/dc/Evaluator.java).

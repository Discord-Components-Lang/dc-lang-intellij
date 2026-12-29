# Справочник Discord Component

Примеры в тёмной теме рендерит сам плагин. Наведите указатель на компонент, аргумент или подстановку в редакторе для быстрой справки.

[message](#message)  
[modal](#modal)  
[action_row](#action_row)  
[string_select](#string_select)  
[short](#short)  
[paragraph](#paragraph)  
[user_select](#user_select)  
[role_select](#role_select)  
[mentionable_select](#mentionable_select)  
[channel_select](#channel_select)  
[section](#section)  
[text](#text)  
[thumbnail](#thumbnail)  
[media_gallery](#media_gallery)  
[file](#file)  
[separator](#separator)  
[container](#container)  
[label](#label)  
[file_upload](#file_upload)  
[radio_group](#radio_group)  
[checkbox_group](#checkbox_group)  
[checkbox](#checkbox)  
[collapsible](#collapsible)  
[overflow_menu](#overflow_menu)  
[menu_action_item](#menu_action_item)  
[color_picker](#color_picker)  
[option](#option)  
[media](#media)  
[item](#item)  
[group](#group)  
[primary](#primary)  
[secondary](#secondary)  
[success](#success)  
[danger](#danger)  
[link](#link)  
[premium](#premium)  

## message

Сообщение Components V2. Допускает до 40 компонентов с учётом вложенности и циклов.

![message](../src/main/resources/docs/message.png)

~~~scss
message Hello(name: String = "Алиса") {
	text("Привет, **$name**!")
}
~~~


## modal

Форма с 1–5 блоками label или text. Если опустить заголовок и идентификатор, плагин возьмёт имя формы.

![modal](../src/main/resources/docs/modal.png)

~~~scss
modal Contact(title="Связаться с нами") {
	label("Имя") { short("name") }
}
~~~

- `title` — String · Заголовок формы, до 45 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.

## action_row

Группирует до 5 кнопок или меню действий. Селект занимает весь ряд.

![action_row](../src/main/resources/docs/action_row.png)

~~~scss
action_row {
	success("Принять", "yes")
	danger("Отклонить", "no")
}
~~~


## string_select

Список из 1–25 вариантов option. Размещается в action_row сообщения или label формы.

![string_select](../src/main/resources/docs/string_select.png)

~~~scss
string_select("mode", placeholder="Сложность") {
	option("Обычная", "normal")
	option("Высокая", "hard")
}
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 150 символов.
- `min_values` — Int · Минимум выбранных значений от 0 до 25. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 25. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## short

Однострочное поле ввода внутри label.

![short](../src/main/resources/docs/short.png)

~~~scss
short("name")
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 100 символов.
- `value` — String · Предзаполненное поле, до 4000 символов.
- `min_length` — Int · Минимальная длина ввода от 0 до 4000.
- `max_length` — Int · Верхняя граница длины ввода от 1 до 4000. Если нужно показать лимит заранее, укажите его в description у label.
- `required` — Bool · Обязательное поле формы. По умолчанию true.

## paragraph

Многострочное поле ввода внутри label.

![paragraph](../src/main/resources/docs/paragraph.png)

~~~scss
paragraph("story", placeholder="Расскажите о себе")
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 100 символов.
- `value` — String · Предзаполненное поле, до 4000 символов.
- `min_length` — Int · Минимальная длина ввода от 0 до 4000.
- `max_length` — Int · Верхняя граница длины ввода от 1 до 4000. Если нужно показать лимит заранее, укажите его в description у label.
- `required` — Bool · Обязательное поле формы. По умолчанию true.

## user_select

Выбор участников сервера. Discord подставит список пользователей при открытии меню.

![user_select](../src/main/resources/docs/user_select.png)

~~~scss
user_select("squad", placeholder="Участники", max_values=5)
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 150 символов.
- `min_values` — Int · Минимум выбранных значений от 0 до 25. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 25. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.
- `default_values` — List&lt;User&gt; · Предвыбранные участники. Например, people: List&lt;User&gt; = ["123"] и default_values=people. Число выбранных элементов должно попадать в диапазон min_values…max_values.

## role_select

Выбор ролей сервера в сообщении или форме.

![role_select](../src/main/resources/docs/role_select.png)

~~~scss
role_select("rank", placeholder="Выберите роль")
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 150 символов.
- `min_values` — Int · Минимум выбранных значений от 0 до 25. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 25. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.
- `default_values` — List&lt;Role&gt; · Предвыбранные роли. Например, roles: List&lt;Role&gt; = ["456"] и default_values=roles. Число выбранных элементов должно попадать в диапазон min_values…max_values.

## mentionable_select

Участники и роли в одном списке. В default_values укажите тип каждой записи.

![mentionable_select](../src/main/resources/docs/mentionable_select.png)

~~~scss
mentionable_select("invite", placeholder="Кого пригласить?")
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 150 символов.
- `min_values` — Int · Минимум выбранных значений от 0 до 25. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 25. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.
- `default_values` — List&lt;Mentionable&gt; · Участники и роли, выбранные при открытии. Объявите targets: List&lt;Mentionable&gt; = ["user:123", "role:456"] и передайте default_values=targets, max_values=2. Можно написать [author, team], если author: User и team: Role. У ID без префикса неизвестен тип. Число выбранных элементов должно попадать в диапазон min_values…max_values.

## channel_select

Выбор канала. Укажите имена типов каналов в channel_types.

![channel_select](../src/main/resources/docs/channel_select.png)

~~~scss
channel_select("dest", channel_types=[TEXT, ANNOUNCEMENT],
	placeholder="Канал для новостей")
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `placeholder` — String · Подсказка до ввода или выбора, до 150 символов.
- `min_values` — Int · Минимум выбранных значений от 0 до 25. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 25. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.
- `default_values` — List&lt;Channel&gt; или List&lt;Category&gt; · Каналы, выбранные при открытии. Например, rooms: List&lt;Channel&gt; = ["123"] и default_values=rooms. Учитывайте channel_types. Число выбранных элементов должно попадать в диапазон min_values…max_values.
- `channel_types` — List&lt;ChannelType&gt; · Типы каналов, например [TEXT, VOICE, FORUM]. Варианты — TEXT, DM, VOICE, GROUP_DM, CATEGORY, ANNOUNCEMENT, ANNOUNCEMENT_THREAD, PUBLIC_THREAD, PRIVATE_THREAD, STAGE_VOICE, DIRECTORY, FORUM, MEDIA.

## section

Объединяет от 1 до 3 текстов с одним элементом справа. Добавьте кнопку, thumbnail или overflow_menu.

![section](../src/main/resources/docs/section.png)

~~~scss
section {
	text("**Приглашение**")
	text("Вас ждут в команде")
	success("Вступить", "join")
}
~~~


## text

Показывает текст с Markdown и эмодзи. Тройные кавычки позволяют писать на нескольких строках. Общий лимит text в сообщении или форме — 4000 символов.

![text](../src/main/resources/docs/text.png)

~~~scss
text("""
	> :inbox_tray: **Выдача задачи**
	1. Откройте список задач.
	2. Выберите исполнителя.
""")
~~~

- `content` — String · Текст с Markdown и подстановками $name, ${author.mention}. Время Discord — &lt;t:1793974800:f&gt;, число секунд с эпохи Unix. После последнего двоеточия выберите стиль t, T, d, D, f, F, s, S или R. Экранирование — \", \$ и \\. В тройных кавычках отступы в начале строк игнорируются. Для переноса в обычной строке используйте \n.

## thumbnail

Квадратная миниатюра в section. Принимает ссылку на изображение или вложение.

![thumbnail](../src/main/resources/docs/thumbnail.png)

~~~scss
thumbnail("attachment://map.png", size=MEDIUM)
~~~

- `url` — String · URL медиа или attachment://имя для файла из папки attachments. Для внешнего превью нужен HTTPS.
- `description` — String · Альтернативное описание медиа, до 1024 символов.
- `spoiler` — Bool · Скрыть содержимое до нажатия.
- `size` — Размер миниатюры · LARGE_RESPONSIVE, LARGE, MEDIUM_RESPONSIVE, MEDIUM, SMALL. responsive уменьшается при нехватке места.

## media_gallery

Галерея из 1–10 изображений или видео. Один кадр виден целиком. Для нескольких файлов раскладка зависит от их количества и порядка элементов media.

![media_gallery](../src/main/resources/docs/media_gallery.png)

~~~scss
media_gallery {
	media("attachment://map.png", description="Карта")
	media("attachment://key.png", spoiler=true)
}
~~~


## file

Прикреплённый файл. При отправке бот должен загрузить файл с указанным именем.

![file](../src/main/resources/docs/file.png)

~~~scss
file("attachment://rules.pdf")
~~~

- `url` — String · Ссылка вида attachment://имя.расширение. Для превью положите файл в папку attachments проекта.
- `spoiler` — Bool · Скрыть содержимое до нажатия.

## separator

Отступ между блоками сообщения. Линию можно отключить.

![separator](../src/main/resources/docs/separator.png)

~~~scss
separator(divider=true, spacing=LARGE)
~~~

- `divider` — Bool · Показывать горизонтальную линию. По умолчанию true.
- `spacing` — Отступ · SMALL или LARGE. По умолчанию SMALL.

## container

Карточка сообщения с необязательной полосой цвета слева. Вложенные container не поддерживаются.

![container](../src/main/resources/docs/container.png)

~~~scss
container(color=hex("#5865F2")) {
	text("## Экспедиция")
	text("Сбор в **18:00**")
}
~~~

- `color` — RGB · Цвет полосы слева. Допустимы hex("#5865F2"), rgb(88, 101, 242) или число 0…16777215.
- `spoiler` — Bool · Скрыть содержимое до нажатия.

## label

Подпись для одного поля формы или селекта. Не более 45 символов.

![label](../src/main/resources/docs/label.png)

~~~scss
label("Имя", description="Будет видно игрокам") {
	short("hero", placeholder="Ваш персонаж")
}
~~~

- `title` — String · Видимый текст, до 45 символов.
- `description` — String · Пояснение под подписью, до 100 символов.

## file_upload

Поле загрузки до 10 файлов в форме. Ограничение расширений помогает выбрать нужные файлы.

![file_upload](../src/main/resources/docs/file_upload.png)

~~~scss
file_upload("images", file_types=[IMAGE], max_values=3)
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `min_values` — Int · Минимум выбранных значений от 0 до 10. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 10. Не меньше min_values.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `file_types` — До 10 типов файлов, например [IMAGE, VIDEO, AUDIO, ".pdf"].

## radio_group

Один выбор из 2–10 вариантов option. Только один вариант может быть выбран изначально.

![radio_group](../src/main/resources/docs/radio_group.png)

~~~scss
radio_group("path") {
	option("Север", "n", default=true)
	option("Юг", "s")
}
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `required` — Bool · Обязательное поле формы. По умолчанию true.

## checkbox_group

Выбор нескольких значений из 1–10 вариантов option.

![checkbox_group](../src/main/resources/docs/checkbox_group.png)

~~~scss
checkbox_group("days", max_values=2) {
	option("Суббота", "sat", default=true)
	option("Воскресенье", "sun")
}
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `required` — Bool · Обязательное поле формы. По умолчанию true.
- `min_values` — Int · Минимум выбранных значений от 0 до 10. В форме ноль требует required=false.
- `max_values` — Int · Максимум выбранных значений от 1 до 10. Не меньше min_values.

## checkbox

Один флажок в форме. Возвращает логическое значение.

![checkbox](../src/main/resources/docs/checkbox.png)

~~~scss
checkbox("accept", default=true)
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `default` — Bool · Выбрать этот вариант при открытии.

## collapsible

Раскрывающийся список из 1–10 блоков item. Вложенные раскрывающиеся списки запрещены.

![collapsible](../src/main/resources/docs/collapsible.png)

~~~scss
collapsible {
	item("Маршрут", expanded=true) {
		text("Перевал → Долина")
	}
	item("Ночлег") { text("Лагерь") }
}
~~~


## overflow_menu

Меню в ряду или секции. Допускает 1–8 групп и до 8 действий суммарно.

![overflow_menu](../src/main/resources/docs/overflow_menu.png)

~~~scss
overflow_menu {
	group("Команда") {
		menu_action_item("Выйти", "leave", style=DANGER)
	}
}
~~~


## menu_action_item

Действие внутри group. Для ссылки задайте style=LINK и url вместо custom_id.

![menu_action_item](../src/main/resources/docs/menu_action_item.png)

~~~scss
menu_action_item("Новости", custom_id="mai22")
menu_action_item("Блог", style=LINK,
	url="https://discord.com/blog")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `style` — Стиль · DEFAULT, DANGER, LINK.
- `description` — String · Пояснение под подписью, до 100 символов.
- `url` — String · Адрес для перехода по ссылке, до 512 символов. Исключает custom_id.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## color_picker

Выбор цвета в форме. Discord вернёт целое число RGB.

![color_picker](../src/main/resources/docs/color_picker.png)

~~~scss
color_picker("color", default=hex("#5865F2"))
~~~

- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `default` — RGB · Начальный цвет как Int, hex() или rgb().
- `required` — Bool · Обязательное поле формы. По умолчанию true.

## option

Пункт списка или группы. Значение value должно быть уникальным в списке.

![option](../src/main/resources/docs/option.png)

~~~scss
option("Обычная", "normal", default=true)
~~~

- `title` — String · Видимый текст, до 100 символов.
- `value` — String · Значение для бота, до 100 символов.
- `description` — String · Пояснение под подписью, до 100 символов.
- `default` — Bool · Выбрать этот вариант при открытии.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.

## media

Отдельное изображение или видео внутри media_gallery. Нажмите на фото в HTML-превью, чтобы увидеть его целиком.

![media](../src/main/resources/docs/media.png)

~~~scss
media("attachment://map.png", description="Карта")
~~~

- `url` — String · URL медиа или attachment://имя для файла из папки attachments. Для внешнего превью нужен HTTPS.
- `description` — String · Альтернативное описание медиа, до 1024 символов.
- `spoiler` — Bool · Скрыть содержимое до нажатия.

## item

Раскрывающийся блок с заголовком и хотя бы одним вложенным компонентом.

![item](../src/main/resources/docs/item.png)

~~~scss
item("Награды", expanded=true) { text("25 монет") }
~~~

- `title` — String · Видимый текст, до 100 символов.
- `description` — String · Пояснение под подписью, до 100 символов.
- `expanded` — Bool · Развернуть блок при первом показе.

## group

Раздел меню с необязательным заголовком и действиями menu_action_item.

![group](../src/main/resources/docs/group.png)

~~~scss
group("Команда") { menu_action_item("Пригласить", "add") }
~~~

- `title` — String · Видимый текст, до 80 символов.

## primary

Кнопка primary в action_row или section. Стиль задаётся именем.

![primary](../src/main/resources/docs/primary.png)

~~~scss
primary("Выбрать", "pick")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## secondary

Кнопка secondary в action_row или section. Стиль задаётся именем.

![secondary](../src/main/resources/docs/secondary.png)

~~~scss
secondary("Выбрать", "pick")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## success

Кнопка success в action_row или section. Стиль задаётся именем.

![success](../src/main/resources/docs/success.png)

~~~scss
success("Выбрать", "pick")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## danger

Кнопка danger в action_row или section. Стиль задаётся именем.

![danger](../src/main/resources/docs/danger.png)

~~~scss
danger("Выбрать", "pick")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `custom_id` — String · Уникальный идентификатор действия, от 1 до 100 символов. Возвращается боту.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## link

Кнопка link в action_row или section. Стиль задаётся именем.

![link](../src/main/resources/docs/link.png)

~~~scss
link("Документация", "https://docs.discord.com")
~~~

- `title` — String · Видимый текст, до 80 символов.
- `url` — String · Адрес для перехода по ссылке, до 512 символов. Исключает custom_id.
- `emoji` — String · Например :inbox_tray:, 📥 или &lt;:имя:ID&gt;. Наберите двоеточие для выбора эмодзи.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

## premium

Кнопка premium в action_row или section. Стиль задаётся именем.

![premium](../src/main/resources/docs/premium.png)

~~~scss
premium("123456789")
~~~

- `sku_id` — String · Числовой ID товара для premium. Исключает текст, эмодзи, ссылку и custom_id.
- `disabled` — Bool · true отключает действие. Доступно только в сообщениях.

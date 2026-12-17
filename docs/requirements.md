# Movie Library features

*Функции Movie Library*

Movie Library lets each user keep a personal film collection and find films to watch based on titles already in that collection. It runs in a browser in both the Windows desktop setup and the cloud deployment. The following sections describe implemented behavior and the configuration it depends on.

*Movie Library позволяет вести личную коллекцию и искать фильмы для просмотра на основе уже сохранённых. И локальная версия Windows, и облачная открываются в браузере. Ниже описаны реализованные функции и настройки, от которых они зависят.*

See [Application architecture](architecture.md) for the code structure, database and deployment. [Project README](../README.md)

*Устройство кода, базы и развёртывания описано в документе «Устройство приложения».*

## 1. Sign in and manage an account

*Вход и управление аккаунтом*

- **Registration and access.** In an open local setup, a user can register with their name, email and password. The cloud deployment requires a valid invitation. An invitation is tied to the recipient's email, can be used once and expires after 24 hours. After registration the user can sign in and open their own collection.  
  *Регистрация и доступ. При открытой локальной регистрации пользователь вводит имя, почту и пароль. В облачной версии требуется действующее приглашение. Оно привязано к почте получателя, действует 24 часа и используется один раз. После регистрации пользователь входит в свою коллекцию.*
- **Account settings.** Open **My account** from the header to view the account, change the password with the current password or delete the account and its personal collection. With mail delivery configured, users can confirm their email and recover access to an account with a verified address. A confirmation link expires after 24 hours and a password reset link after 30 minutes. Changing or resetting a password invalidates previous sessions.  
  *Настройки аккаунта. Раздел **«Мой аккаунт»** в верхней панели позволяет посмотреть профиль, сменить пароль с помощью текущего или удалить аккаунт вместе с личной коллекцией. При настроенной почте можно подтвердить адрес и восстановить доступ к аккаунту с подтверждённым адресом. Ссылка подтверждения действует 24 часа, ссылка сброса пароля — 30 минут. Смена или сброс пароля прекращает действие прежних сеансов.*
- **Owner tools.** The active account with the configured, verified owner email can view accounts, send invitations, disable and re-enable other accounts, or delete them. Deletion requires the owner's password. Disabling an account stops its existing access.  
  *Инструменты владельца. Активный аккаунт с настроенной и подтверждённой почтой владельца позволяет просматривать список аккаунтов, отправлять приглашения, отключать, включать и удалять чужие аккаунты. Для удаления требуется пароль владельца. Отключение аккаунта прекращает его текущий доступ.*

## 2. Add films and manage the collection

*Добавление фильмов и ведение коллекции*

- **Add a film.** In **My films**, select **Add manually** and enter a title. Other details, including the year, director, genres, description and poster link, can be filled in when known. A film can also be saved from TMDB with its available metadata, poster and cast. A repeated catalog import reuses the saved entry for that account.  
  *Добавление. В разделе **«Мои фильмы»** нажмите **«Добавить вручную»** и укажите название. Год, режиссёра, жанры, описание и ссылку на постер можно заполнить, если они известны. Фильм также можно сохранить из TMDB с доступными сведениями, постером и актёрским составом. При повторном импорте приложение использует уже сохранённую запись этого аккаунта.*
- **Lists and impressions.** Each entry can be marked **Watched**, **Favorite** or **Watchlist**. The overall rating is optional and is always visible in the impressions form. It runs from half a star to five stars in half-star steps. Additional optional ratings for story, atmosphere, visual style and music are available in an expandable section. Users can save what they liked or disliked, a personal note and a main genre.  
  *Списки и впечатления. У фильма можно отметить **«Просмотрено»**, **«Избранное»** и **«Хочу посмотреть»**. Общая оценка необязательна, её поле всегда видно в форме впечатлений. Можно поставить от половины до пяти звёзд с шагом в ползвезды. Дополнительные оценки за сюжет, атмосферу, визуальный стиль и музыку раскрываются отдельно и тоже необязательны. Можно записать, что понравилось или не понравилось, оставить личную заметку и указать основной жанр.*
- **Edit or remove an entry.** For any saved film, a user can edit the title, year, director and description. The edits affect their collection and keep statuses, ratings and notes. Films imported from TMDB can be reset to catalog details. Removing an entry deletes that user's saved card and impressions.  
  *Правки и удаление. У любого сохранённого фильма можно изменить название, год, режиссёра и описание. Изменения действуют в личной коллекции и сохраняют статусы, оценки и заметки. Для фильма из TMDB можно вернуть сведения каталога. Удаление записи убирает сохранённую карточку и впечатления этого пользователя.*
- **Posters.** A direct HTTPS image link in **My poster link** replaces the poster for that account. Clearing the link restores the original poster if one exists. The card displays a placeholder if the chosen image is missing or fails to load.  
  *Постеры. Прямая HTTPS-ссылка на изображение в поле **«Ссылка на мой постер»** заменяет постер в коллекции этого аккаунта. Очистка ссылки возвращает исходный постер, если он есть. Если выбранного изображения нет или оно не загружается, появляется заглушка.*

## 3. Search, filter and browse saved films

*Поиск, фильтрация и просмотр сохранённых фильмов*

- **Collection search.** The search matches parts of saved film titles and director names without regard to letter case. Actor names are included when the actor option is enabled. Users can filter by list, main genre, year and minimum personal rating and sort by recently added or title A–Z.  
  *Поиск по коллекции. Поиск находит фрагменты названий сохранённых фильмов и имён режиссёров без учёта регистра. При включённой опции учитываются и имена актёров. Доступны фильтры по списку, основному жанру, году и минимальной личной оценке, а также сортировка по недавно добавленным или по названию.*
- **Poster views.** Regular and compact layouts are independent of **Show all posters**. Compact cards reserve two lines under the title for year and genre, then one collection status. The personal rating remains visible in the full card. **Show all posters** loads more pages as the user scrolls. A manual load-more control is available when using page-by-page browsing. The interface shows the collection size and the matching count when filtering.  
  *Виды постеров. Обычный и компактный режимы работают независимо от настройки **«Показывать все постеры»**. В компактной карточке под названием зарезервированы две строки для года с жанром и одной отметки коллекции. Личная оценка видна в полной карточке. Опция **«Показывать все постеры»** подгружает страницы при прокрутке. При постраничном просмотре можно вручную загрузить ещё фильмы. Интерфейс показывает размер коллекции и число совпадений при фильтрации.*

## 4. Search the external catalog

*Поиск во внешнем каталоге*

Use **What to watch → Search TMDB** and choose **Film title**, **Director** or **Actor**. For a person search, select the correct person and open their directed films or cast credits. Results show available posters and summaries. Users can see which films are already saved and add a new film to the watchlist. Direct TMDB search is available after the server is configured with a TMDB read token.

*Откройте **«Что посмотреть» → «Поиск в TMDB»** и выберите **«Название фильма»**, **«Режиссёр»** или **«Актёр»**. При поиске по человеку выберите его в результатах и откройте фильмы, которые он снял или в которых сыграл. Выдача показывает доступные постеры и описания. Видно, какие фильмы уже сохранены, а новый фильм можно добавить в «Хочу посмотреть». Для прямого поиска в TMDB серверу нужен токен чтения каталога.*

## 5. Get recommendations and give feedback

*Получение рекомендаций и обратная связь*

- **Starting films and criteria.** Select one to ten films already imported from TMDB in **What to watch**. Turn genres, themes, same director, shared cast, favorite actors and liked performances on or off for the current search. A favorite actor applies across the account. A liked performance is saved on a specific film card and can separately influence recommendations.  
  *Фильмы-ориентиры и критерии. В разделе **«Что посмотреть»** выберите от одного до десяти фильмов, сохранённых из TMDB. Для текущего запроса можно включать и выключать жанры, темы, того же режиссёра, общий актёрский состав, любимых актёров и понравившиеся роли. Любимый актёр относится ко всему аккаунту. Понравившаяся роль отмечается в конкретной карточке и может отдельно влиять на подбор.*
- **Optional preferences and results.** Set a year range, maximum running time, result count or catalog tags to favor or avoid. Mood options can favor gothic tags or skip very dark tags. The same-director option verifies director credits. The result list excludes saved films and previously hidden suggestions and explains the reasons attached to each recommendation.  
  *Дополнительные настройки и результаты. Можно указать диапазон лет, предельную длительность, число результатов или теги каталога для предпочтений и исключений. Настройки атмосферы могут учитывать готические теги или пропускать очень мрачные теги. Опция «Тот же режиссёр» проверяет сведения о режиссёре. В выдачу не попадают сохранённые и ранее скрытые фильмы, а рядом с рекомендациями приведены причины подбора.*
- **Feedback.** Under **Not for me**, choose **Too formulaic** to hide the film and record a reason, or **Hide without a reason** to hide it without adding a reason. **Already watched** saves or updates the film as watched and updates the collection status shown in the catalog. Hidden titles are excluded for that account.  
  *Обратная связь. В меню **«Мне не подходит»** можно выбрать **«Попсовый фильм»**, чтобы скрыть фильм с причиной, или **«Скрыть без причины»**. Действие **«Уже смотрела»** сохраняет новый фильм как просмотренный или обновляет уже сохранённый и меняет отметку в каталоге. Скрытые фильмы исключаются из подбора этого аккаунта.*

## 6. Language and access outside the app

*Языки и внешние ссылки*

- **Three interface languages.** The language controls are ordered English, French and Russian. Changing the language switches interface text and selects available localized catalog details. User-written text stays as entered. Russian-original films prefer Russian catalog titles, summaries and cast names when available. Other films use English cast names when available.  
  *Три языка интерфейса. Переключатели идут в порядке английский, французский, русский. Переключение меняет язык интерфейса и выбирает доступные переводы сведений каталога. Пользовательский текст сохраняется в исходном виде. Для русскоязычных фильмов при наличии данных предпочтительны русские названия, описания и имена актёров. Для остальных фильмов используются английские имена актёров, когда они доступны.*
- **Portfolio and contact.** The footer links to the author's GitHub profile. **Contact the author** opens an email draft in the visitor's default mail app. The cloud link opens the normal sign-in screen for invited users.  
  *Портфолио и связь. Внизу страницы есть ссылка на профиль автора в GitHub. **«Связаться с автором»** открывает черновик письма в почтовой программе, выбранной у посетителя по умолчанию. Ссылка на облачную версию ведёт к обычному экрану входа для приглашённых пользователей.*

The desktop and cloud collections are independent. A film, rating or account created in one deployment is stored in that deployment's database.

*Локальная и облачная коллекции независимы. Фильм, оценка или аккаунт сохраняются в базе той версии, где их создали.*

# Лабораторна робота №5. Потоки вводу-виводу

## Мета

Навчитися працювати з символьними потоками Java (`Reader`/`Writer`), створювати власні фільтруючі потоки (`FilterReader`/`FilterWriter`) і читати дані з мережі через `HttpURLConnection`.

## Завдання

1. Знайти у текстовому файлі рядок з найбільшою кількістю слів.
2. Зашифрувати файл і розшифрувати його назад. Ключ задається одним символом. Шифрування треба реалізувати через нащадків `FilterWriter`/`FilterReader`.
3. Завантажити HTML-сторінку за URL і порахувати, скільки разів зустрічається кожен тег. Результат вивести двічі: за алфавітом і за частотою.

## Структура програми

| Файл | Призначення |
|---|---|
| `Main.java` | Консольне меню, введення даних, обробка помилок |
| `files/FileManager.java` | Відкриття файлів у UTF-8, читання рядків, копіювання `Reader` → `Writer` буфером 4096 символів |
| `text/MaxWordsLine.java` | Підрахунок слів (`split("\\s+")`) і пошук рядка з максимумом |
| `encryptor/EncryptingWriter.java` | `FilterWriter`: до коду кожного символу додає ключ |
| `encryptor/DecryptingReader.java` | `FilterReader`: від коду кожного прочитаного символу віднімає ключ |
| `encryptor/Encryptor.java` | Поєднує файлові потоки з фільтрами |
| `scraper/Scraper.java` | Читає сторінку посимвольно і рахує теги; компаратори `BY_NAME` і `BY_COUNT` |

## Реалізація

**Пошук рядка.** `FileManager.readLines` читає файл через `BufferedReader`. `MaxWordsLine.find` проходить по рядках і запам'ятовує перший рядок з найбільшою кількістю слів. Для порожнього файлу повертається `null`, і програма пише «File is empty».

**Шифрування.** `EncryptingWriter` перевизначає `write(int)`, `write(char[], int, int)` і `write(String, int, int)`, тож кожен символ, що проходить через потік, зсувається на `key`. `DecryptingReader` перевизначає обидва варіанти `read` і зсуває символи назад. Ключ — один символ, отже це шифр зсуву по таблиці Unicode. Файли відкриваються в UTF-8, і зашифрований текст записується без втрат.

**Підрахунок тегів.** `Scraper` відкриває `HttpURLConnection` (GET, власний `User-Agent`) і читає відповідь посимвольно. Після `<` накопичується ім'я тегу: літери, цифри і `-`. Ім'я зараховується, лише якщо починається з літери. Тому закривні теги (`</p>`), коментарі та `<!DOCTYPE>` не потрапляють у статистику. Лічильники зберігаються в `HashMap` через `merge`, далі перетворюються у список `record TagStatistic` і сортуються одним із двох компараторів.

**Помилки.** `IOException` (немає файлу, мережа недоступна) і `IllegalArgumentException` (порожнє введення, ключ довший за один символ, некоректний URL) перехоплюються в головному циклі. Після помилки меню показується знову.

## Результати

Файл з рядками `a b` / `one two three four five` / *(порожній)* / `x y z`:

```
Choose: 1
File path: multi.txt
Words: 5
one two three four five
```

Шифрування `main.txt` ключем `K` і розшифрування:

```
Choose: 2
Source file: main.txt   Target file: enc.txt   Key character: K
Encrypted into enc.txt
Choose: 3
Source file: enc.txt    Target file: dec.txt   Key character: K
Decrypted into dec.txt
```

Початок `enc.txt`: `º½°¸k»¾À¸k´¾k¾´¸»·Äk...`. Команда `cmp dec.txt main.txt` не знаходить відмінностей: розшифрований файл збігається з оригіналом байт у байт.

Обробка помилок:

```
File path: /nope.txt
I/O error: /nope.txt (No such file or directory)

Key character: KK
Invalid input: key must be exactly one character
```

Теги на `https://example.com`:

```
--- By tag name ---          --- By frequency ---
body         1               body         1
head         1               head         1
html         1               html         1
link         1               link         1
meta         2               p            1
p            1               script       1
script       1               style        1
style        1               title        1
title        1               meta         2
```

## Скриншоти

![Головний клас `Main.java`: меню та обробка помилок](../screens/lab5/main-1.png)

*Рис. 1. Головний клас `Main.java`: меню та обробка помилок*

![`Main.java`: шифрування, розшифрування і підрахунок тегів](../screens/lab5/main-2.png)

*Рис. 2. `Main.java`: шифрування, розшифрування і підрахунок тегів*

![`FileManager.java`: відкриття файлів у UTF-8 і копіювання](../screens/lab5/file-manager.png)

*Рис. 3. `FileManager.java`: відкриття файлів у UTF-8 і копіювання*

![`Encryptor.java`: поєднання файлових потоків із фільтрами](../screens/lab5/encryptor.png)

*Рис. 4. `Encryptor.java`: поєднання файлових потоків із фільтрами*

![`EncryptingWriter.java`: нащадок `FilterWriter`](../screens/lab5/encrypt-writer.png)

*Рис. 5. `EncryptingWriter.java`: нащадок `FilterWriter`*

![`DecryptingReader.java`: нащадок `FilterReader`](../screens/lab5/decryptor-reader.png)

*Рис. 6. `DecryptingReader.java`: нащадок `FilterReader`*

![`Scraper.java`: підрахунок тегів на веб-сторінці](../screens/lab5/scraper.png)

*Рис. 7. `Scraper.java`: підрахунок тегів на веб-сторінці*

![Результат роботи: рядок із найбільшою кількістю слів у `main.txt` (99 слів), шифрування ключем `w` у `target.txt` і розшифрування в `decrypted.txt`](../screens/lab5/result.png)

*Рис. 8. Результат роботи: рядок із найбільшою кількістю слів у `main.txt` (99 слів), шифрування ключем `w` у `target.txt` і розшифрування в `decrypted.txt`*

## Висновки

Фільтруючі потоки дозволяють додати шифрування до будь-якого `Reader`/`Writer`, не змінюючи код копіювання файлів: `FileManager.copy` не знає, що дані шифруються. Відкриття файлів з явним кодуванням UTF-8 гарантує, що після шифрування й розшифрування текст збігається з оригіналом. Для підрахунку тегів вистачило простого посимвольного розбору: повний HTML-парсер тут не потрібен.

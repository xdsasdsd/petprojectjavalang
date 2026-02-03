File Transfer Utility (Java)
Простая консольная утилита на Java для передачи файлов по сети (TCP/IP). Проект состоит из двух приложений: многопоточного сервера (ServerApp) и клиента (ClientApp).

Проект реализует все обязательные и необязательные требования тестового задания, включая:

Многопоточный сервер с использованием пула потоков ExecutorService.
Передачу файлов в обе стороны (download/upload).
Парсинг аргументов командной строки.
Отображение прогресса передачи.
Атомарное сохранение файлов (через временный .part файл).
Корректную обработку Ctrl+C для graceful shutdown с помощью ShutdownHook.
⚙️ Требования
Java Development Kit (JDK) версии 17 или выше.
Apache Maven для сборки проекта.
🚀 Установка зависимостей (для Ubuntu/WSL)
Если у вас не установлены JDK и Maven, выполните следующую команду в вашем терминале:


sudo apt update
sudo apt install openjdk-17-jdk maven
Чтобы проверить успешность установки:


java -version
mvn -version
🛠️ Сборка проекта
Клонируйте репозиторий или скачайте исходный код.

Откройте терминал и перейдите в корневую директорию проекта (file-transfer-java).

Запустите команду сборки Maven:


mvn clean package
Эта команда скомпилирует исходный код и создаст один исполняемый .jar файл в директории target/. Он будет называться примерно так: file-transfer-java-1.0-SNAPSHOT-jar-with-dependencies.jar.

🏃 Запуск
Для работы требуется два терминала.

📋 Примеры использования
Предполагается, что сервер уже запущен.

Пример 1: Скачивание файла с сервера (GET)
Убедитесь, что на стороне сервера существует файл, который можно скачать. Например, создадим его в папке /tmp:


echo "This is a test file from the server!" > /tmp/server_data.txt
Запустите клиент для скачивания этого файла в текущую директорию под именем downloaded_file.txt:


# Синтаксис: -src <IP-адрес>:<удаленный-путь> -dst <локальный-путь>
java -cp target/file-transfer-java-1.0-SNAPSHOT-jar-with-dependencies.jar com.example.filetransfer.ClientApp -src 127.0.0.1:/tmp/server_data.txt -dst ./downloaded_file.txt
Вы увидите прогресс передачи, и файл появится в вашей текущей директории.

Пример 2: Загрузка файла на сервер (PUT)
Создайте файл на стороне клиента, который хотите загрузить:

echo "Hello, server! This file is from a client." > ./client_data.txt
Запустите клиент для отправки этого файла на сервер в директорию /tmp под именем uploaded_from_client.txt:

# Синтаксис: -src <локальный-путь> -dst <IP-адрес>:<удаленный-путь>
java -cp target/file-transfer-java-1.0-SNAPSHOT-jar-with-dependencies.jar com.example.filetransfer.ClientApp -src ./client_data.txt -dst 127.0.0.1:/tmp/uploaded_from_client.txt
После завершения загрузки вы можете проверить наличие файла на сервере:

cat /tmp/uploaded_from_client.txt
📐 Архитектура проекта
Код организован в несколько пакетов для лучшей читаемости и поддержки:

com.example.filetransfer: Содержит главные классы ServerApp и ClientApp.
com.example.filetransfer.common: Содержит общие перечисления-дескрипторы для протокола (OperationType, ResponseStatus).
com.example.filetransfer.utils: Содержит утилитные классы.
FileUtils: Аналог "библиотеки для работы с файловой системой".
ProgressPrinter: Аналог "библиотеки для отображения прогресса".

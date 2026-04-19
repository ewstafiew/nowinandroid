#!/usr/bin/env bash
#
# Copyright 2026 The Android Open Source Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

# Script to run only KaspressoNavigationTest and build Allure report

set -euo pipefail

TEST_CLASS="com.google.samples.apps.nowinandroid.ui.KaspressoNavigationTest"
EXPECTED_RESULTS_COUNT=5
REPORT_DIR="allure-report-last"
APP_PACKAGE="com.google.samples.apps.nowinandroid.demo.debug"
TEST_PACKAGE="${APP_PACKAGE}.test"
TEST_RUNNER="com.google.samples.apps.nowinandroid.core.testing.NiaTestRunner"
INSTALL_TASKS=(
    ":app:installDemoDebug"
    ":app:installDemoDebugAndroidTest"
)
DEVICE_ALLURE_CANDIDATES=(
    "/sdcard/allure-results"
    "/storage/emulated/0/Documents/allure-results"
)

echo "==================================================="
echo "ДЗ 8: Kaspresso test для Now in Android"
echo "==================================================="
echo ""

# Check required tools
if ! command -v adb >/dev/null 2>&1; then
    echo "❌ Ошибка: adb не найден в PATH"
    exit 1
fi

if ! command -v allure >/dev/null 2>&1; then
    echo "❌ Ошибка: allure не найден в PATH"
    exit 1
fi

# Check if a device/emulator is connected
echo "Проверяю подключение устройства..."
if ! adb get-state >/dev/null 2>&1; then
    echo "❌ Ошибка: устройство не подключено"
    echo "Запустите эмулятор или подключите устройство"
    exit 1
fi

echo "✅ Устройство подключено"
echo ""

# Clean old local and device-side results
echo "🧹 Очищаю старые результаты..."
rm -rf allure-results "$REPORT_DIR"
for path in "${DEVICE_ALLURE_CANDIDATES[@]}"; do
    adb shell rm -rf "$path"
done
# На Android 13+ Allure может писать во внутренний storage приложения.
adb shell run-as "$APP_PACKAGE" rm -rf files/build/allure-results >/dev/null 2>&1 || true

# Build/install target APKs and run only target instrumentation test class.
echo "📦 Устанавливаю app и androidTest APK..."
./gradlew "${INSTALL_TASKS[@]}"

echo "🧪 Запускаю только KaspressoNavigationTest через adb instrumentation..."
INSTRUMENTATION_OUTPUT=$(mktemp)
TEST_EXIT_CODE=0
if ! adb shell am instrument -w \
    -e class "$TEST_CLASS" \
    "$TEST_PACKAGE/$TEST_RUNNER" | tee "$INSTRUMENTATION_OUTPUT"; then
    TEST_EXIT_CODE=$?
fi

if ! grep -q "OK (${EXPECTED_RESULTS_COUNT} tests)" "$INSTRUMENTATION_OUTPUT"; then
    echo "⚠️ Предупреждение: instrumentation не сообщила об ожидаемом количестве тестов"
    TEST_EXIT_CODE=1
fi

# Pull and validate Allure raw results
echo "📥 Ищу allure-results на устройстве..."
DEVICE_ALLURE_PATH=""
for path in "${DEVICE_ALLURE_CANDIDATES[@]}"; do
    if adb shell "[ -d '$path' ]" >/dev/null 2>&1; then
        DEVICE_ALLURE_PATH="$path"
        break
    fi
done

if [[ -n "$DEVICE_ALLURE_PATH" ]]; then
    echo "✅ Найдено во внешнем storage: $DEVICE_ALLURE_PATH"
    adb pull "$DEVICE_ALLURE_PATH" ./allure-results
elif adb shell run-as "$APP_PACKAGE" find files/build/allure-results -maxdepth 0 >/dev/null 2>&1; then
    echo "✅ Найдено во внутреннем storage: /data/data/$APP_PACKAGE/files/build/allure-results"
    adb exec-out run-as "$APP_PACKAGE" sh -c 'cd files/build && tar -cf - allure-results' | tar -xf - -C .
else
    echo "❌ Ошибка: allure-results не найден на устройстве"
    echo "Проверенные пути: ${DEVICE_ALLURE_CANDIDATES[*]} и /data/data/$APP_PACKAGE/files/build/allure-results"
    exit 1
fi


RESULT_FILES_COUNT=$(find ./allure-results -name "*-result.json" | wc -l | tr -d ' ')
echo "🔢 Найдено result-файлов: $RESULT_FILES_COUNT (ожидалось: $EXPECTED_RESULTS_COUNT)"
if [[ "$RESULT_FILES_COUNT" != "$EXPECTED_RESULTS_COUNT" ]]; then
    echo "⚠️ Предупреждение: количество result-файлов не совпадает с ожиданием"
fi

echo "🔎 Проверяю, что результаты содержат KaspressoNavigationTest..."
if ! grep -R "KaspressoNavigationTest" ./allure-results >/dev/null 2>&1; then
    echo "⚠️ Предупреждение: KaspressoNavigationTest не найден в allure-results"
fi

# Generate HTML report
echo "📊 Генерирую HTML-отчёт Allure..."
allure generate ./allure-results -o "./$REPORT_DIR" --clean

rm -f "$INSTRUMENTATION_OUTPUT"

if [[ "$TEST_EXIT_CODE" -ne 0 ]]; then
    echo "❌ Инструментальные тесты завершились с ошибкой"
    exit "$TEST_EXIT_CODE"
fi

echo ""
echo "==================================================="
echo "✅ Тест выполнен и отчёт собран"
echo "==================================================="
echo ""
echo "📁 Raw results: ./allure-results"
echo "🌐 HTML report: ./$REPORT_DIR/index.html"
echo ""

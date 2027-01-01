#!/usr/bin/env python3
"""Capture current, real v4 screens on a clean Android emulator (no fixture progress)."""
import pathlib
import re
import subprocess
import time
import xml.etree.ElementTree as ET

OUT = pathlib.Path("screenshots")
OUT.mkdir(exist_ok=True)
PACKAGE = "com.example.bondsflashcards"


def adb(*args, binary=False):
    return subprocess.check_output(["adb", *args], text=not binary)


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/window.xml")
    return list(ET.fromstring(adb("shell", "cat", "/sdcard/window.xml")).iter("node"))


def find(needle):
    for attempt in range(10):
        try:
            candidates = []
            for n in nodes():
                label = n.get("text", "") + " " + n.get("content-desc", "")
                if needle.casefold() in label.casefold():
                    bounds = list(map(int, re.findall(r"\d+", n.get("bounds", ""))))
                    if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                        candidates.append((len(label), bounds, label))
            if candidates:
                return min(candidates)[1]
        except (ET.ParseError, subprocess.CalledProcessError):
            pass
        time.sleep(1)
    raise RuntimeError(f"Screen text not found: {needle}")


def tap(needle):
    x1, y1, x2, y2 = find(needle)
    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))
    time.sleep(0.7)


def screenshot(name, expected):
    find(expected)
    time.sleep(0.8)
    data = adb("exec-out", "screencap", "-p", binary=True)
    assert data.startswith(b"\x89PNG\r\n\x1a\n") and len(data) > 20000, name
    (OUT / name).write_bytes(data)
    print(f"{name}: {len(data)} bytes; visible '{expected}'", flush=True)


def launch():
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    time.sleep(2)


adb("shell", "pm", "clear", PACKAGE)
adb("shell", "cmd", "uimode", "night", "no")
adb("shell", "wm", "size", "1080x2340")
adb("shell", "wm", "density", "420")
launch()
screenshot("01-home.png", "Урок дня:")
tap("Урок дня:")
screenshot("02-lesson.png", "Что такое номинал обычной облигации?")
tap("Рыночная цена")
screenshot("03-feedback.png", "Неверно. Правильный ответ:")
answers = [
    "Её эмитент",
    "Предусмотренную выпуском процентную выплату",
    "Дата возврата оставшегося основного долга по графику",
    "950 ₽",
    "Чтобы компенсировать накопленную до сделки часть купона",
    "100 ₽",
    "Да, например при дефолте или продаже по более низкой цене",
    "Облигация — это долг:",
    "За счёт разницы между ценой покупки и номиналом",
    "100% от номинала",
    "Она растёт",
]
for index, answer in enumerate(answers, 2):
    tap("Далее")
    find(f"Вопрос {index} из 12")
    tap(answer)
tap("Показать результат")
screenshot("04-result.png", "11 из 12")
tap("В меню")
screenshot("05-completed.png", "Урок дня выполнен!")
tap("38 XP")
screenshot("06-progress.png", "Уровень и опыт")
adb("shell", "cmd", "uimode", "night", "yes")
adb("shell", "am", "force-stop", PACKAGE)
launch()
screenshot("07-dark.png", "Урок дня выполнен!")

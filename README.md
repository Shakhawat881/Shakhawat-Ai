# Shakhawat AI

Hi, I am Shakhawat. I am a first year student and I am still learning.

This is my small Android app. I made it for my own phone.

## What this app does

- It is a chat app in one place.
- It can use free AI providers like Gemini, Groq, OpenRouter, DeepSeek and Cerebras.
- If one provider limit is finished, it automatically switches to the next provider.
- It shows the AI apps already installed on my phone in one place.
- It also has some agent tools with Accessibility, like scroll, tap, back and home.

## About API keys

This app has no API key inside it.

You need your own free API key. You paste your key in the Settings screen inside the app. The key is stored only on your phone. It is not sent to me or to any other place.

Please never share your API key with anyone. Do not put your key in GitHub.

## How to build

You need JDK 17 and Android SDK build-tools 34.

Set these first:

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
```

Then run:

```bash
./build.sh
```

The APK will be made in the `build` folder.

Note: the app icon PNG files are not in this repo. You can add your own icon PNG files in `app/res/mipmap-*` folders, or remove the icon lines from `AndroidManifest.xml` for a simple build. The ready APK is not uploaded here. I can share it later in Releases if needed.

## Honest note

This is my learning project. It is not perfect. I am improving it slowly.

Thank you for visiting my project.

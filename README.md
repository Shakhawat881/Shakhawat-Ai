# Shakhawat AI

**All your free AI in one app. If one limit finishes, it switches to the next one automatically.**

Hi, I am Shakhawat. I am a first year student and I am still learning.
I made this small Android app for my own phone, because I use many free AI apps and I was tired of switching apps when the free limit finished.

## What this app does

- **Chat in one place** — chat with free AI providers: Gemini, Groq, OpenRouter, DeepSeek and Cerebras.
- **Auto-switch** — if one provider's limit is finished, the app automatically tries the next provider. You do not need to stop and change apps.
- **Your keys stay on your phone** — you paste your own free API key in Settings. The key is saved only on your phone.
- **AI apps launcher** — it shows the AI apps already installed on your phone in one place. Type your question, tap an app, and the question is copied for you to paste there.
- **Agent tools** — some small Accessibility tools, like scroll, tap by text, back and home.

## How to get free keys

You need at least one free key. Two keys are better, because then auto-switch can work.

1. Open the app and go to **Settings**.
2. Tap **Get free key** for Gemini or Groq. It will open the provider website.
3. Make a free account there, create a key, and copy it.
4. Come back to the app, paste the key, and tap **Save Keys**.
5. Go to **Chat** and start asking.

Free key pages:

- Gemini: https://aistudio.google.com/apikey
- Groq: https://console.groq.com/keys
- OpenRouter: https://openrouter.ai/keys
- DeepSeek: https://platform.deepseek.com/api_keys
- Cerebras: https://cloud.cerebras.ai

Please never share your API key with anyone. Do not put your key in GitHub or in a screenshot.

## How to build and install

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

The APK will be made in the `build` folder. Copy the APK to your phone and install it. Android may ask you to allow "Install unknown apps" because this app is not from Play Store.

Note: the app icon PNG files are not in this repo. You can add your own icon PNG files in `app/res/mipmap-*` folders, or remove the icon lines from `AndroidManifest.xml` for a simple build. The ready APK is not uploaded here yet. I can share it later in Releases if people want it.

For the agent tools, you need to turn on Accessibility for this app yourself in Android Settings. Only turn it on if you understand what it does. Do not give Accessibility permission to apps you do not trust.

## Honest note

This is my learning project. It is not perfect and I am improving it slowly.
If you find a problem, you can open an issue and tell me. Simple words are fine.

Thank you for visiting my project.

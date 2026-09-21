#!/bin/sh
set -eu

sdk_root="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -z "$sdk_root" ]; then
    echo "Set ANDROID_SDK_ROOT to your Android SDK directory." >&2
    exit 1
fi

ndk_build="$sdk_root/ndk/28.2.13676358/ndk-build"
if [ ! -x "$ndk_build" ]; then
    echo "Android NDK 28.2.13676358 is required: $ndk_build" >&2
    exit 1
fi

"$ndk_build" -C third_party/andengine \
    NDK_PROJECT_PATH=. NDK_APPLICATION_MK=jni/Application.mk
"$ndk_build" -C third_party/andengine-box2d \
    NDK_PROJECT_PATH=. NDK_APPLICATION_MK=jni/Application.mk

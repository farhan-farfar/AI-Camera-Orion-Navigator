cmake_minimum_required(VERSION 3.22.1)
project(orion_ncnn)

set(CMAKE_CXX_STANDARD 17)

# ==============================================================================
# Orion Navigator - NCNN Native Build Configuration
# ==============================================================================
# Uses Tencent NCNN directly (including built-in pixel conversion, resizing,
# and letterbox padding via ncnn::Mat) for minimal APK size and zero ABI mismatch.
# ==============================================================================

# --- NCNN Configuration ---
set(ncnn_DIR ${CMAKE_SOURCE_DIR}/ncnn-android-vulkan/${ANDROID_ABI}/lib/cmake/ncnn)

if(NOT EXISTS "${ncnn_DIR}")
    message(FATAL_ERROR
        "\n"
        "========================================================================\n"
        " NCNN library not found!\n"
        "========================================================================\n"
        " Expected path: ${ncnn_DIR}\n"
        "\n"
        " Please download the NCNN Android Vulkan package from:\n"
        "   https://github.com/Tencent/ncnn/releases\n"
        "\n"
        " Then extract it to:\n"
        "   app/src/main/cpp/ncnn-android-vulkan/\n"
        "\n"
        " The directory should contain ABI folders like arm64-v8a/\n"
        "========================================================================\n"
    )
endif()

find_package(ncnn REQUIRED)

# --- Orion NCNN Shared Library ---
add_library(orion_ncnn SHARED
    orion_jni.cpp
    yolo_detector.cpp
)

target_include_directories(orion_ncnn PRIVATE
    ${CMAKE_SOURCE_DIR}/ncnn-android-vulkan/${ANDROID_ABI}/include
)

target_link_libraries(orion_ncnn
    ncnn
    android
    jnigraphics
    log
)

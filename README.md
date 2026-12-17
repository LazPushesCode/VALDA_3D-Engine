![VALDA 3D Engine Banner](assets/VALDA_FINAL.png)

### Table of Contents
| Section | Description |
| --------- | --------- | 
| [About](#about) | Overview of the VALDA 3D software rasterizer and the motivation behind building it |
| [Mesh Generation](#mesh-generation) | Procedural generation of vertex/index primitives |
| [Lighting](#lighting) | Per-pixel point, spot, and directional lighting | 
| [Texture Sampling](#texture-sampling) | Nearest-neighbor and bilinear texture filtering across meshes |
| [Engine Architecture](#engine-architecture) | Overview of VALDA's engine design |
| [Memory Efficiency and Data Layout](#memory-efficiency-and-data-layout) | Flat primitive arrays and cache-friendly buffer memory layout |
| [Animation](#animation) | Keyframe system for entity and vertex group animation |
| [Benchmark Testing](#benchmark-testing) | Single-variable and multi-feature performance metrics |
| [User Input Controls](#user-input-controls) | Keyboard bindings for camera and engine controls |
| [Run Instructions](#run-instructions) | Engine requirements along with compile and execution directions |

<br><br>

## About

<br>

### **What is it?**
**VALDA** is a multi-threaded, tile-based CPU software rasterizer written in Java built from scratch without external graphics APIs. It provides custom math and rendering classes to transform 3D geometry, apply lighting values, sample textures, and render frames on screen.

<br>

### **Motive**
The VALDA engine grew out of hands-on studying in linear algebra, computer graphics, and system design-researching how mathematical transforms, clipping, and rasterizing can turn raw numbers into real-time rendered visuals. Working on this project bridged the gap between abstract math and low-level rendering behavior.
<br><br>

## Mesh Generation

VALDA is capable of generating various geometric shapes including cubes, pyramids, spheres, and custom polygons. The engine requires a list of vertices and applicable indices in order to render the mesh.

| Parameter | Shader | Wireframe |
| :--- | :---: | :---: |
| **Render** | <img src="assets/MESHES_DEMO.png" alt="Mesh Generation" width="480" /> | <img src="assets/WIREFRAME_DEMO.png" alt="Wireframed Meshes" width="480" /> |

<br><br>
## Lighting

Lighting is evaluated per-pixel during texture sampling, using light intensity and distance attenuation to determine the final shaded pixel color. VALDA supports three light types - **point, spot, and directional** - giving you flexible control over light in the scene.

| Parameter | Point | Spot | Directional |
| :--- | :---: | :---: | :---:|
| **Render** | <img src="assets/POINTLIGHT_DEMO.png" alt="Point Light" width="260" /> | <img src="assets/SPOTLIGHT_DEMO.png" alt="Spotlight" width="260" /> | <img src="assets/DIRECTIONAL_DEMO.png" alt="Directional Light" width="260" /> |
| **Intensity** | 1 | 1 | 1 |
| **Linear** | 0.05 | 0.05 | - |
| **Quadratic** | 0.05 | 0.05 | - |
| **Inner Cutoff** | - | 0.8 | - |
| **Outer Cutoff** | - | 0.7 | - |
| **Yaw** | - | 0 | 0 |
| **Pitch** | - | 0 | -90 |

<br><br>
## Texture Sampling

VALDA utilizes UV texture mapping and barycentric coordinates to assign color to an interpolated pixel belonging to an entity. Images below use bilinear texture filtering.

| Parameter | With Lighting | No Lighting |
| :--- | :---: | :---: | 
| **Render** | <img src="assets/TEXTURE_SAMPLING_DEMO.png" alt="Texture with light" width="480" /> | <img src="assets/TEXTURE_SAMPLING_NO_LIGHT_DEMO.png" alt="Texture no light" width="480" /> |

<br><br>

## Engine Architecture

<br>

### Class Architecture Diagram

Entity relationship diagram showcasing class ownership and responsibilities across the engine. The Engine class orchestrates the TriangleManager, AnimationManager, WindowManager, InputManager and TileManager systems, each handling a specified task in the rendering loop. Users pass a Scene class - which manages all Entity, Light, and Camera objects - into the engine, while all rendering math is computed under the hood. 

<p align"center">
  <img src="assets/class_diagram.png" alt="VALDA Engine Class Architecture Diagram" width = "1080"/>
</p>

<br>

### Rendering Pipeline

Breakdown of how local mesh vertices are passed through the pipeline and eventually converted to screen pixels.

[![Rendering Pipeline](assets/Engine_Pipeline.drawio.png)](https://github.com/LazPushesCode/VALDA_3D-Engine/blob/main/assets/Engine_Pipeline.drawio.png?raw=true)
*Click the diagram to view in full resolution.*

<br><br>

## Memory Efficiency and Data Layout

To minimize garbage collector overhead, the engine uses flat primitive arrays and pre-allocated buffers: 

* **Contiguous Stride Buffers:** Vertex values are packed into flat double[] arrays to improve CPU cache locality and reduce cache misses (Example: INITIAL_MESH_STRIDE = 6 for [x, y, z, w, u, v], expanding to 12 values per vertex once normal and tangent vectors are baked in).

<br>

* **Global Scene Buffers and Offsets:** The Scene class packs entity geometry values into shared global arrays and assigns offsets to each Entity, avoiding repeated array allocations during rendering.

<br>

* **Tile Buffers:** The screen is divided into partitioned tiles, each owning its own colorBuffer and depthBuffer. Worker threads rasterize assigned tiles in parallel without sharing mutable pixel buffers.

<br><br>

## Animation

VALDA includes an animation system allowing the user to submit blueprints to the manager for continuous movement of an entity or a group of vectors on that entity.

The **AnimationManager** tracks all active animation instances and interpolates entity transforms, orientations, and camera/vector paths over keyframes.

<p align="center">
  <img src="assets/Animation_DEMO.gif" alt="Animation DEMO" width="720" />
</p>
The GIF showcases animation on an entity's vertex groups-grouping vertices into columns so the AnimationManager can apply keyframe animation to each group independently.

<br><br>

## Benchmark Testing

Below are a series of single-variable benchmark results isolating the performance impact of each rendering feature. Every test locks a shared configuration after a 100-frame JVM warmup, scaling one parameter at a time.

<br><br>

Testing is performed on a **12th Gen Intel(R) Core(TM) i7-12650H** using **Java version "23.0.1"**

<br>

<p align="center">
  <img src="assets/TESTING2_DEMO.png" alt="Testing DEMO" width="720" />
</p>


### Threads
| **Worker Threads** | **Avg FPS** | **Time** | 
| :--- | :---: | :---: |
| 1 Thread | 42 FPS | 23.82 ms |
| 2 Threads | 64.5 FPS | 15.43 ms |
| 4 Threads | 62.7 FPS | 15.83 ms |
| 8 Threads | 86.5 FPS | 11.45 ms |
| 16 Threads | 109.4 FPS | 9.20 ms |

-> **Configuration:** (1,000 triangles, 1920x1080, bilinear texture filtering, no lights)

-> **Summary:** The jump from 1 to 2 threads resulted in a 42.75% increase in performance, while a jump from 1 to 16 threads estimated to be 88.74%. The data reveals how important higher thread counts are towards CPU rendering, making it a near necessity when scaling into multi-feature processing.

<br>

### Triangles

| **Triangle Count** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| :--- | :---: | :---: | :---: |
| 100 | 122.2 FPS | 8.18 ms | |
| 1,000 | 109.4 FPS | 9.20 ms | |
| 10,000 | 83.4 FPS | 11.99 ms | |
| 25,000 | 56.9 FPS | 17.59 ms | |
| 50,000 | 40.9 FPS | 24.46 ms | |

-> **Configuration:** (1920x1080, bilinear texture filtering, no lights, 16 threads)

-> **Summary:"** An increase of 100 triangles to 1000 triangles outputs an 11% decrease in performance. 

<br>

### Screen Resolution
| **Resolution** | **Pixel Count** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| :--- | :---: | :---: | :---: | | 
| 800x600 | 480,000 | 302 FPS | 3.30 ms | |
| 1280x720 | 921,600 | 186 FPS | 5.38 ms | |
| 1920x1080 | 2,073,600 | 109.4 FPS | 9.20 ms | |

-> **Configuration:** (1000 triangles, bilinear texture filtering, no lights, 16 threads)

-> **Summary:** 

<br>

### Lighting
| **Light Type** | **Avg FPS** | **Time** | **Time vs. No Light)** |
| :--- | :---: | :---: | :---: |
| No Lights | 109.4 FPS | 9.20 ms | BaseLine |
| 1 Directional | 85.3 FPS | 11.71 ms |  |
| 1 Point | 82 FPS | 12.18 ms | |
| 1 Spot | 81.6 FPS | 12.26 ms | |
| All 3 (Dir + Point + Spot) | 63.5 FPS | 15.75 ms | |

-> **Configuration:** (1000 triangles, 1920x1080, bilinear texture filtering, 16 threads)

<br>

### Texture Filtering
| **Filtering Mode** | **Avg FPS** | **Time** |
| :--- | :---: | :---: |
| Nearest-Neighbor (Not Textured) | 121.6 FPS | 8.22 ms |
| Bilinear (Not Textured) | 118.3 FPS | 8.45 ms | 
| Nearest-Neighbor (Textured) | 113.4 FPS | 8.81 ms |
| Bilinear (Textured) | 109.4 FPS | 9.20 ms |

-> **Configuration:** (1000 triangles, 1920x1080, no lights, 16 threads)

<br>

### Multi-Feature Workloads
| **Rendering Mode** | **Configuration** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| ----- | ----- | ----- | ----- | ----- |
| **Lightweight** | 2,000 tris, 1280×720, Nearest, 1 Directional Light, 16 threads | 192.1 FPS | 5.21 ms | |
| **Balanced** | 10,000 tris, 1920×1080, Nearest, 1 Directional Light, 16 threads | 86.2 FPS | 11.6 ms | |
| **Medium** | 10,000 tris, 1920×1080, Bilinear, 2 Lights (Dir + Point), 16 threads | 71.6 FPS | 13.97 ms | |
| **High** | 25,000 tris, 1920×1080, Bilinear, 3 Lights (Dir + Point + Spot), 16 threads | 50.3 FPS | 19.89 ms | |
| **Extreme** | 50,000 tris, 1920×1080, Bilinear, 3 Lights (Dir + Point + Spot), 16 threads | 35.3 FPS | 28.31 ms | |

<br><br>

## User Input Controls

The engine supports full custom keyboard bindings, but requires rewiring in order to add more keybinds. Below are the default controls to move around when running the renderer.

| Shortcut | Action |
|----------|--------|
| W | Move Forward |  
| A | Move Left |  
| S | Move Backward |  
| D | Move Right |  
| Shift | Toggle Sprint |  
| V | Wireframe |  
| Ctrl | Move Down |  
| Space | Move Up |  
| ↑ | Look Up |  
| ← | Look Left |  
| ↓ | Look Down |  
| → | Look Right |  

<br><br>

## Run Instructions

**Specifications**: 
* **JDK 23 or higher** (must be run from repository root so 'assets\' are seen).

<br>

**Compile Instructions**: 
* javac -d out src/*.java

<br>

**Run**: 
* java -cp out Main

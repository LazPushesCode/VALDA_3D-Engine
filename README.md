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
| [Shadow Mapping](#shadow-mapping) | Projection of shadows onto surfaces |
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

The **AnimationManager** tracks all active animation instances and interpolates entity transforms, orientations, scaling, and camera/vector paths over keyframes.

<p align="center">
  <img src="assets/AnimationTest2.gif" alt="Animation DEMO" width="500" />
  <img src="assets/SPLINE_DEMO.gif" alt="Animation DEMO" width="500" />
</p>

* The left GIF showcases animation on an entity's vertex groups-grouping vertices into columns so the AnimationManager can apply keyframe animation to each group independently.

<br>

* The right GIF showcases Catmull-Rom Spline animation on an entity, with the option to see the full path by toggling it with input 'P'.

<br><br>

## Shadow Mapping

This feature allows objects in front of a light source to cast shadows onto objects behind it. Using both light and camera perspectives, shadows can accurately project themselves and create a more immersive scenery. **Shadow mapping** in VALDA is still in early development and will undergo a few optimizations to improve frametime.

<p align"center">
  <img src="assets/Shadows.png" alt="Shadow Mapping" width = "1080"/>
</p>


## Benchmark Testing

Below are a series of single-variable benchmark results isolating the performance impact of each rendering feature. Every test locks a shared configuration after a 100-frame JVM warmup, scaling one parameter at a time.

<br><br>

Testing is performed on a **12th Gen Intel(R) Core(TM) i7-12650H** using **Java version "23.0.1"**

<br>

<p align="center">
  <img src="assets/TESTING2_DEMO.png" alt="Testing DEMO" width="720" />
</p>


### Threads
| **Worker Threads** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| :--- | :---: | :---: | :---: |
| 1 Thread | 44.1 FPS | 22.6 ms | Baseline |
| 2 Threads | 69.3 FPS | 14.44 ms | 36.11% |
| 4 Threads | 72.2 FPS | 13.85 ms | 38.72% | 
| 8 Threads | 95.4 FPS | 10.48 ms | 53.63% |
| 16 Threads | 109.4 FPS | 9.20 ms | 59.29% |

-> **Configuration:** (1,000 triangles, 1920x1080, bilinear texture filtering, no lights)

-> **Summary:** Analyzing the jumps in performance, there is an exponential increase in speed going from 1 to 2 threads. Adding further threads provide small improvements, but plataues slightly after 8.

<br>

### Triangles

| **Triangle Count** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| :--- | :---: | :---: | :---: |
| 100 | 122.2 FPS | 8.18 ms | Baseline |
| 1,000 | 109.4 FPS | 9.20 ms | 12.47% |
| 10,000 | 83.4 FPS | 11.99 ms | 46.58% |
| 25,000 | 56.9 FPS | 17.59 ms | 115.04% |
| 50,000 | 40.9 FPS | 24.46 ms | 119.02% |

-> **Configuration:** (1920x1080, bilinear texture filtering, no lights, 16 threads)

-> **Summary:"** 100-1000 triangles has minimal performance drops with first signs of struggle at 10,000. Rendering time appears to scale linearly with the number of triangles.

<br>

### Screen Resolution
| **Resolution** | **Pixel Count** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| :--- | :---: | :---: | :---: | :---: | 
| 800x600 | 480,000 | 302 FPS | 3.30 ms | Baseline |
| 1280x720 | 921,600 | 186 FPS | 5.38 ms | 63.03% |
| 1920x1080 | 2,073,600 | 109.4 FPS | 9.20 ms | 178.79% |

-> **Configuration:** (1000 triangles, bilinear texture filtering, no lights, 16 threads)

-> **Summary:** Between 480,000 and 2,073,600 pixels, there is a 178.79% increase in frametime. A drop of 200 fps and a 5.9 ms increase in rendering time showcases how greater number of pixels can slow down the CPU greatly.

<br>

### Lighting
| **Light Type** | **Avg FPS** | **Time** | **Time vs. No Light** |
| :--- | :---: | :---: | :---: |
| No Lights | 109.4 FPS | 9.20 ms | Baseline |
| 1 Directional | 85.3 FPS | 11.71 ms | 27.28% |
| 1 Point | 82 FPS | 12.18 ms | 32.39% |
| 1 Spot | 81.6 FPS | 12.26 ms | 33.26% |
| All 3 (Dir + Point + Spot) | 63.5 FPS | 15.75 ms | 71.20% |

-> **Configuration:** (1000 triangles, 1920x1080, bilinear texture filtering, 16 threads)

-> **Summary:** Each light reduces performance by a decent margin with directional having the least impact compared to point and spot, which are relatively the same. Rendering all 3 simultaneously does show there is a linear decrease when adding additional lights to the engine.

<br>

### Texture Filtering
| **Filtering Mode** | **Avg FPS** | **Time** | **Texture vs. No Texture** |
| :--- | :---: | :---: | :---: |
| Nearest-Neighbor (Not Textured) | 121.6 FPS | 8.22 ms | Baseline |
| Nearest-Neighbor (Textured) | 113.4 FPS | 8.81 ms | 7.18% |
| Bilinear (Not Textured) | 118.3 FPS | 8.45 ms | Baseline |
| Bilinear (Textured) | 109.4 FPS | 9.20 ms | 8.88% |

-> **Configuration:** (1000 triangles, 1920x1080, no lights, 16 threads)

-> **Summary:** Though textures do decrease the performance of the engine, they are not too costly when compared to other features. Additionally, the performance hit going from nearest-neighbor to bilinear filtering modes is almost negligible, giving more reason to use the latter.

<br>

### Multi-Feature Workloads
| **Rendering Mode** | **Configuration** | **Avg FPS** | **Time** | **Time vs. Baseline** |
| ----- | ----- | ----- | ----- | ----- |
| **Lightweight** | 2,000 tris, 1280×720, Nearest, 1 Directional Light, 16 threads | 192.1 FPS | 5.21 ms | Baseline |
| **Balanced** | 10,000 tris, 1920×1080, Nearest, 1 Directional Light, 16 threads | 86.2 FPS | 11.6 ms | 122.65% |
| **Medium** | 10,000 tris, 1920×1080, Bilinear, 2 Lights (Dir + Point), 16 threads | 71.6 FPS | 13.97 ms | 168.14% |
| **High** | 25,000 tris, 1920×1080, Bilinear, 3 Lights (Dir + Point + Spot), 16 threads | 50.3 FPS | 19.89 ms | 281.77%  |
| **Extreme** | 50,000 tris, 1920×1080, Bilinear, 3 Lights (Dir + Point + Spot), 16 threads | 35.3 FPS | 28.31 ms | 443.38% |

-> **Summary:** Scaling from lightweight to extreme still maintains over 35 fps with 25 times more triangles, 2.25 times more pixels, bilinear texture filtering and 3 lights, all on a CPU. 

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
| P | Animation Path Visible |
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

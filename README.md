# Data Compression — Assignment 4: Vector Quantization

Java implementation of **Vector Quantization (VQ)** for image compression.

## How it works
- Divides the input BMP image into fixed-size blocks (vectors)
- Trains a **codebook** of representative vectors using a clustering algorithm (similar to k-means)
- Each image block is matched to the nearest codebook entry and encoded as an index
- Decompression replaces each index with the corresponding codebook vector to reconstruct the image

VQ achieves high compression ratios by representing entire image blocks with single codebook indices at the cost of some quality loss (lossy compression).

## Run
```bash
javac src/Main.java
java Main
```

Input: a BMP image file  
Output: `compressed.bin` (encoded) and `decompressed_image.bmp` (reconstructed)

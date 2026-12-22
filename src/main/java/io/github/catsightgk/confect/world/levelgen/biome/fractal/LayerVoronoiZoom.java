package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerVoronoiZoom extends Layer {
    public LayerVoronoiZoom(long seed, Layer parent) {
        super(seed);
        super.parent = parent;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        x -= 2;
        z -= 2;
        byte zoomBits = 2;
        int cellSize = 1 << zoomBits;
        int parentX = x >> zoomBits;
        int parentZ = z >> zoomBits;
        int parentWidth = (width >> zoomBits) + 3;
        int parentLength = (length >> zoomBits) + 3;
        BiomeInfo[] parentBiomes =
                this.parent.getBiomes(parentX, parentZ, parentWidth, parentLength);
        int zoomedWidth = parentWidth << zoomBits;
        int zoomedLength = parentLength << zoomBits;
        BiomeInfo[] zoomedBiomes = new BiomeInfo[zoomedWidth * zoomedLength];

        for (int cellZ = 0; cellZ < parentLength - 1; cellZ++) {
            BiomeInfo northWest = parentBiomes[cellZ * parentWidth];
            BiomeInfo southWest = parentBiomes[(cellZ + 1) * parentWidth];

            for (int cellX = 0; cellX < parentWidth - 1; cellX++) {
                double jitterRange = cellSize * 0.9;
                this.setChunkSeed(
                        (long) cellX + parentX << zoomBits, (long) cellZ + parentZ << zoomBits);
                double northWestX = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange;
                double northWestZ = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange;
                this.setChunkSeed(
                        (long) cellX + parentX + 1L << zoomBits,
                        (long) cellZ + parentZ << zoomBits);
                double northEastX = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange + cellSize;
                double northEastZ = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange;
                this.setChunkSeed(
                        (long) cellX + parentX << zoomBits,
                        (long) cellZ + parentZ + 1L << zoomBits);
                double southWestX = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange;
                double southWestZ = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange + cellSize;
                this.setChunkSeed(
                        (long) cellX + parentX + 1L << zoomBits,
                        (long) cellZ + parentZ + 1L << zoomBits);
                double southEastX = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange + cellSize;
                double southEastZ = (this.nextInt(1024) / 1024.0 - 0.5) * jitterRange + cellSize;
                BiomeInfo northEast = parentBiomes[cellX + 1 + cellZ * parentWidth];
                BiomeInfo southEast = parentBiomes[cellX + 1 + (cellZ + 1) * parentWidth];

                for (int localZ = 0; localZ < cellSize; localZ++) {
                    int outputIndex =
                            ((cellZ << zoomBits) + localZ) * zoomedWidth + (cellX << zoomBits);

                    for (int localX = 0; localX < cellSize; localX++) {
                        double northWestDistance =
                                (localZ - northWestZ) * (localZ - northWestZ)
                                        + (localX - northWestX) * (localX - northWestX);
                        double northEastDistance =
                                (localZ - northEastZ) * (localZ - northEastZ)
                                        + (localX - northEastX) * (localX - northEastX);
                        double southWestDistance =
                                (localZ - southWestZ) * (localZ - southWestZ)
                                        + (localX - southWestX) * (localX - southWestX);
                        double southEastDistance =
                                (localZ - southEastZ) * (localZ - southEastZ)
                                        + (localX - southEastX) * (localX - southEastX);
                        if (northWestDistance < northEastDistance
                                && northWestDistance < southWestDistance
                                && northWestDistance < southEastDistance) {
                            zoomedBiomes[outputIndex++] = northWest;
                        } else if (northEastDistance < northWestDistance
                                && northEastDistance < southWestDistance
                                && northEastDistance < southEastDistance) {
                            zoomedBiomes[outputIndex++] = northEast;
                        } else if (southWestDistance < northWestDistance
                                && southWestDistance < northEastDistance
                                && southWestDistance < southEastDistance) {
                            zoomedBiomes[outputIndex++] = southWest;
                        } else {
                            zoomedBiomes[outputIndex++] = southEast;
                        }
                    }
                }

                northWest = northEast;
                southWest = southEast;
            }
        }

        BiomeInfo[] result = new BiomeInfo[width * length];

        for (int i = 0; i < length; i++) {
            System.arraycopy(
                    zoomedBiomes,
                    (i + (z & cellSize - 1)) * (parentWidth << zoomBits) + (x & cellSize - 1),
                    result,
                    i * width,
                    width);
        }

        return result;
    }
}

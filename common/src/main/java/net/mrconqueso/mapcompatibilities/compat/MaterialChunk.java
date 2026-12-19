package net.mrconqueso.mapcompatibilities.compat;

public interface MaterialChunk {
    MaterialSnapshot mapcompatibilities$getMaterials();

    void mapcompatibilities$setMaterials(MaterialSnapshot snapshot);

    boolean mapcompatibilities$needsDhMaterialRecheck();

    void mapcompatibilities$markDhMaterialsBuilt();
}

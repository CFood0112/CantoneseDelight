# Model texture files

- Whenever creating a new texture for a Blockbench model, also save its PNG as a persistent file in a `textures/` subdirectory beside the `.bbmodel` file. For the current Wok model, use `models/blockbench/textures/`.
- Embedded textures may remain in `.bbmodel` files, but do not use embedded data or temporary files as the only copy of newly created textures.
- Preserve existing face texture assignments and UVs when saving external texture copies. Avoid adding duplicate texture entries.

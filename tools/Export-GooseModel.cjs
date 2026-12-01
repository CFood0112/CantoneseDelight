// Export the authored box-UV model without changing its source or texture.
const fs = require('fs');
const path = require('path');
const root = path.resolve(__dirname, '..');
const model = JSON.parse(fs.readFileSync(path.join(root, 'models/blockbench/goose.bbmodel'), 'utf8'));
const cubes = new Map(model.elements.map(c => [c.uuid, c]));
const lines = [];
let count = 0;
const f = n => `${Number(n)}F`;
function group(g, parent, origin) {
  if ((g.rotation || []).some(n => n !== 0)) throw Error('Rotated groups need explicit export support');
  const parts = g.children.filter(c => typeof c === 'string').map(id => {
    const c = cubes.get(id);
    if (!c || !c.box_uv || c.rotation.some(n => n !== 0)) throw Error('Unsupported cube');
    count++;
    const size = c.to.map((n, i) => n - c.from[i]);
    const xyz = [c.from[0] - g.origin[0], g.origin[1] - c.to[1], c.from[2] - g.origin[2]];
    return `.texOffs(${c.uv_offset.join(', ')}).mirror(${!!c.mirror_uv}).addBox(${[...xyz, ...size].map(f).join(', ')})`;
  });
  const offset = [g.origin[0] - origin[0], origin[1] - g.origin[1], g.origin[2] - origin[2]];
  lines.push(`        var ${g.name} = ${parent}.addOrReplaceChild("${g.name}", CubeListBuilder.create()${parts.join('')}, PartPose.offset(${offset.map(f).join(', ')}));`);
  for (const child of g.children.filter(c => typeof c !== 'string')) group(child, g.name, g.origin);
}
for (const g of model.outliner) group(g, 'root', [0, 24, 0]);
if (count !== model.elements.length) throw Error('Unexported cubes');
const java = `package dev.cfood.cantonesedelight.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generated from models/blockbench/goose.bbmodel by tools/Export-GooseModel.cjs. */
final class GooseGeometry {
    private GooseGeometry() {}
    static ModelPart createRoot() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
${lines.join('\n')}
        return LayerDefinition.create(mesh, ${model.resolution.width}, ${model.resolution.height}).bakeRoot();
    }
}
`;
fs.writeFileSync(path.join(root, 'common/src/main/java/dev/cfood/cantonesedelight/client/GooseGeometry.java'), java);
const dest = path.join(root, 'common/src/main/resources/assets/cantonesedelight/textures/entity/goose.png');
fs.mkdirSync(path.dirname(dest), {recursive:true});
fs.copyFileSync(path.join(root, 'models/blockbench/textures/goose.png'), dest);
console.log(`Exported ${count} cubes, ${model.resolution.width}x${model.resolution.height} texture.`);

'use strict';
// Reproducible 16x16 pixel grids for Owner Review Rounds 1 & 2 revisions
const path = require('path');
const { renderGrid } = require('./png16.cjs');

function applyRevisions(targetDir) {
  renderGrid(path.join(targetDir, 'five_spice_powder.png'), {
    '1': '#A16232', '2': '#BD7B46', '3': '#D69860', '4': '#F0C08A',
    '5': '#854B22', '6': '#52270D', '7': '#6B3716'
  }, [
    '................','................','................','.......11.......',
    '......1231......','.....134356.....','....13243256....','...1334325156...',
    '..123425325376..','..132343255156..','..653423535576..','...6532515576...',
    '....66755766....','......6666......','................','................'
  ]);

  // Cantonese Cookbook (Option C selected by Owner: Upright 3/4 enchanted tome + crisp 7x8 gold 「食」 + purple-gold trim + crimson bookmark; paired with CantoneseCookbookItem.isFoil=true)
  renderGrid(path.join(targetDir, 'cantonese_cookbook.png'), {
    'K': '#1E0E26', 'V': '#3E1C52', 'P': '#703594', 'M': '#A862D4',
    'D': '#42240C', 'B': '#613B16', 'L': '#784C20',
    'Y': '#FFF2A6', 'G': '#E6B235', 'g': '#A3761D',
    'R': '#C51339', 'r': '#892120', 'i': '#611414',
    'W': '#EAE3D5', 'S': '#BEB4A2', 's': '#918775'
  }, [
    '..KMPKKKKKKPMK..',
    '.KPVGLLLLLLGVPK.',
    '.KVLBBBYYBBBLVK.',
    '.KPVLBYYBYYBLVK.',
    '.KVLYgBBGBBgYVK.',
    '.KPVLBYGYGYBLVK.',
    '.KVLBBYBgBGBLVK.',
    '.KPVLBYGYGYBLVK.',
    '.KVLBBYBBgYBLVK.',
    '.KPVLBYgBBGYLVK.',
    '.KVLDDBBBBBDLVK.',
    '.KVSWWWWRWWWWVK.',
    '.KPVSSSSrSSSSVK.',
    '..KVKKKKrKKKKV..',
    '........i.......',
    '................'
  ]);

  renderGrid(path.join(targetDir, 'crispy_roast_pork.png'), {
    '1': '#75462C', '2': '#CF913F', '3': '#E7B957', '4': '#FFE19A',
    '5': '#FFE0C2', '6': '#D8C29B', '7': '#DF8074', '8': '#F3ADA0', '9': '#8D302D'
  }, [
    '................','................','......1111......','....11233211....',
    '..112343234211..','.12332334233221.','.11234233232211.','.15112332321161.',
    '.18551122116671.','.17885511667791.','.19778856777991.','..199778779991..',
    '....11977911....','......1111......','................','................'
  ]);

  renderGrid(path.join(targetDir, 'raw_crispy_roast_pork.png'), {
    '1': '#6E3B36', '2': '#DEC9A6', '3': '#F3E5CA', '4': '#FFF9EB',
    '5': '#FFF0EE', '6': '#DFC8C4', '7': '#D97775', '8': '#F2A7A4', '9': '#9E4244'
  }, [
    '................','................','......1111......','....11233211....',
    '..112343234211..','.13432343234321.','.11234323432211.','.15112332321161.',
    '.18551122116671.','.17885511667791.','.19778856777991.','..199778779991..',
    '....11977911....','......1111......','................','................'
  ]);

  renderGrid(path.join(targetDir, 'char_siu_portion.png'), {
    'P': '#FFFFFF', 'L': '#D9E1EB', 'S': '#93A0B0', 'E': '#556070',
    'C': '#380A07', 'M': '#8C1910', 'R': '#C9331C', 'G': '#ED6C38',
    'W': '#FFE8BA', 'F': '#F0BE99', 'T': '#CF8A62', 'B': '#A35234'
  }, [
    '................','................','....CC.CC.......','..SPSRMRRCC.....',
    '.SPCRFFRFFRCC...','.SPMRTFMRTFMRPS.','.SPLBTFRBTFWRPLS','..SLMBTMRBTFGPLS',
    '...SLLMBCRTFBPLS','....ESLLMRRTGPLS','......ESSLMMRPSE','........EESLLSE.',
    '..........EEEE..','................','................','................'
  ]);

  renderGrid(path.join(targetDir, 'water_spinach.png'), {
    'B': '#DCF29B', 'P': '#AEE060', 'S': '#7AB839', 'T': '#4E8724',
    'H': '#63AB31', 'G': '#3D851F', 'D': '#235711', 'K': '#153809'
  }, [
    '................','.........G......','.......G.HG.G...','......HGDHGDHG..',
    '.....HGGDHGGDGD.','.....HGGDGHGGDD.','....GHGGHGGDK.D.','....SHGSHGGDGD..',
    '...TPSHSPGGDK...','..TBPSBPSGD.....','..TBPSBPST......','.TBPSPST........',
    '.TBPSPT.........','..BPT...........','................','................'
  ]);

  const GOOSE_ROWS = [
    '.....KOOOK......','....KOYRROOK....','....KOR..KOYK...','.....KOR..KEOK..',
    '....KOYYK..KMD..','...KOWYRRK..KD..','...KOWYRRRDK....','..KOWYRYRRMDMK..',
    '..KOYORRYRRMDMK.','..KOYORRRRMMDKK.','..KOYRRRRRMMDK..','..KORRRRRRMMDK..',
    '...KORRRRMMDK...','...KORDKKMDDK...','...KDK...KKDK...','...KK......KK...'
  ];
  renderGrid(path.join(targetDir, 'roast_goose.png'), {
    'W': '#FFF5CC', 'Y': '#F7C268', 'O': '#E67325', 'R': '#C44714',
    'M': '#942A0A', 'D': '#631705', 'K': '#3B0B02', 'E': '#240601'
  }, GOOSE_ROWS);
  renderGrid(path.join(targetDir, 'raw_roast_goose.png'), {
    'W': '#FCE8BA', 'Y': '#ECC378', 'O': '#D99E4E', 'R': '#B87B2E',
    'M': '#915A1B', 'D': '#6B3D0E', 'K': '#452406', 'E': '#2E1703'
  }, GOOSE_ROWS);
  renderGrid(path.join(targetDir, 'raw_goose.png'), {
    'W': '#FFF4ED', 'Y': '#F7DAD0', 'O': '#E8BEAC', 'R': '#CFA08E',
    'M': '#A8796A', 'D': '#805548', 'K': '#57352C', 'E': '#38201A'
  }, GOOSE_ROWS);

  // Unified diagonal white oval platters for the remaining 3 Siu Mei portions (matching approved char_siu_portion)
  renderGrid(path.join(targetDir, 'roast_goose_portion.png'), {
    '1': '#421003', '2': '#93A0B0', '3': '#FFFFFF', '4': '#CC5418', '5': '#8F2909', '6': '#DEC0A4',
    '7': '#B88D6F', '8': '#D9E1EB', '9': '#8C6248', 'A': '#FFF0BD', 'B': '#F08A38', 'C': '#556070'
  }, [
    '................','................','....11.11.......','..232454411.....',
    '.231466466411...','.23547654765432.','.2389764976A4382','..2859754976B382',
    '...2885914769382','....C2885447B382','......C22855432C','........CC2882C.',
    '..........CCCC..','................','................','................'
  ]);

  renderGrid(path.join(targetDir, 'roast_chicken_portion.png'), {
    '1': '#663006', '2': '#93A0B0', '3': '#FFFFFF', '4': '#E3932B', '5': '#AD5C12', '6': '#FAF0E1',
    '7': '#DFCCB4', '8': '#D9E1EB', '9': '#B89E80', 'A': '#FFF8CC', 'B': '#F7BC4D', 'C': '#556070'
  }, [
    '................','................','....11.11.......','..232454411.....',
    '.231466466411...','.23547654765432.','.2389764976A4382','..2859754976B382',
    '...2885914769382','....C2885447B382','......C22855432C','........CC2882C.',
    '..........CCCC..','................','................','................'
  ]);

  renderGrid(path.join(targetDir, 'crispy_roast_pork_portion.png'), {
    '1': '#70411E', '2': '#93A0B0', '3': '#FFFFFF', '4': '#D99634', '5': '#FCE08B', '6': '#FFF7F2',
    '7': '#DF8276', '8': '#D9E1EB', '9': '#B0564E', 'A': '#7A322E', 'B': '#556070'
  }, [
    '................','................','....11.11.......','..232454511.....',
    '.231465465411...','.23467467464532.','.238976976974382','..28A97A97679382',
    '...288A97A979382','....B288A9779382','......B228AA932B','........BB2882B.',
    '..........BBBB..','................','................','................'
  ]);
}

function renderCookbookCandidates(outDir) {
  const PAL_BC = {
    'K': '#1E0E26', 'V': '#3E1C52', 'P': '#703594', 'M': '#A862D4',
    'D': '#42240C', 'B': '#613B16', 'L': '#784C20',
    'Y': '#FFF2A6', 'G': '#E6B235', 'g': '#A3761D',
    'R': '#C51339', 'r': '#892120', 'i': '#611414',
    'W': '#EAE3D5', 'S': '#BEB4A2', 's': '#918775'
  };
  renderGrid(path.join(outDir, 'cookbook_optA.png'), {
    '1': '#2B1806', 'A': '#1A0D04', '2': '#522E10', 'B': '#694C18', 'L': '#7D5C20', 'D': '#44250A',
    'R': '#C51339', 'r': '#9D1B37', 'i': '#7A1622',
    'Y': '#FFF2A6', 'G': '#E6B235', 'g': '#A3761D',
    'W': '#DEDEDE', 'S': '#B7B7B7', 's': '#949494'
  }, [
    '........111.....','......11RrL11...','....112BYYGBL1..','..11RrgYBBBYBL1.',
    '112BLYgBBGBBYBD1','12BBBBBYGYGBBBD1','12BBBBgYBgGBBDD1','11S2BBYGYGBBBrR1',
    'A2WS2BYBBgYBBRr1','.A2WSBYgBBGYBriA','..A2WS2DDDsSRriA','...A2WSsSsSsriA.',
    '....A2WsDDDiAA..','.....A2DDAAA....','......AAAA......','................'
  ]);
  renderGrid(path.join(outDir, 'cookbook_optB.png'), PAL_BC, [
    '.....KMPKKKKPMK.','....KPVGLLLLLGVK','....KVLBBYYGBLVK','...KPVLgYBBBYLVK',
    '...KVLYgBGBBYLVK','..KPVLBBYGYGBLVK','..KVLBBgYBgGBLVK','.KPVLBBYGYGBBLVK',
    '.KVLBBBYBBgYBLVK','KPVLBBYgBBGYYLVK','KVLDDBBBBBBBDWVK','KVSWWWWRWWWWsSVK',
    '.KVSSSSrSSSSsVK.','..KVKKKrKKKKVK..','.......i........','................'
  ]);
  renderGrid(path.join(outDir, 'cookbook_optC.png'), PAL_BC, [
    '..KMPKKKKKKPMK..','.KPVGLLLLLLGVPK.','.KVLBBBYYBBBLVK.','.KPVLBYYBYYBLVK.',
    '.KVLYgBBGBBgYVK.','.KPVLBYGYGYBLVK.','.KVLBBYBgBGBLVK.','.KPVLBYGYGYBLVK.',
    '.KVLBBYBBgYBLVK.','.KPVLBYgBBGYLVK.','.KVLDDBBBBBDLVK.','.KVSWWWWRWWWWVK.',
    '.KPVSSSSrSSSSVK.','..KVKKKKrKKKKV..','........i.......','................'
  ]);
}

if (require.main === module) {
  applyRevisions(path.resolve(__dirname, '../../../common/src/main/resources/assets/cantonesedelight/textures/item'));
  console.log('Applied Owner review round 1 & 2 revisions.');
}
module.exports = { applyRevisions, renderCookbookCandidates };

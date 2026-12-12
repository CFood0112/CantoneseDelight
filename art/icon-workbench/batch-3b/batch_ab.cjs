'use strict';
const fs = require('fs');
const path = require('path');
const { renderGrid } = require('./png16.cjs');

const OUT = path.join(__dirname, 'out');
const LATEST = 'C:/Users/CFood/Desktop/work/mcmod/Cantonese_Delight/local/item-icon-latest';
const GARLIC_WB = path.resolve(__dirname, '../garlic/study-01/garlic.png');

fs.mkdirSync(OUT, { recursive: true });

// 1. Copy strong approved/clean drafts directly into workbench out/
for (const id of ['salt','cantonese_cookbook','bean_sprouts','burnt_mess','cooking_oil','maltose','seawater_bottle','soy_milk','soy_sauce','white_vinegar']) {
  fs.copyFileSync(path.join(LATEST, `${id}.png`), path.join(OUT, `${id}.png`));
}
fs.copyFileSync(GARLIC_WB, path.join(OUT, 'garlic.png'));

const SPRITES = {
  // Oyster sauce: classic corked bottle silhouette matching the 7-bottle family, with dark savory oyster sauce + crimson/gold Cantonese label band
  oyster_sauce: {
    palette: {
      c: '#C79258', d: '#8F5D2E', // cork
      g: '#DCEAF7', b: '#94B0C9', s: '#58748E', // glass rim & reflection
      h: '#6E4630', m: '#3F2417', k: '#24120A', // dark rich oyster sauce
      r: '#C83228', R: '#8E1D17', y: '#F2C94C'  // red & gold label band
    },
    rows: [
      '................',
      '......ccdd......',
      '.....gbccds.....',
      '......gbbs......',
      '......ghms......',
      '.....gbhmks.....',
      '....gbhhmmks....',
      '....ghmmmmks....',
      '....grryyrRs....',
      '....grryyrRs....',
      '....ghmmmmks....',
      '....ghmmmmks....',
      '....gbhmmkks....',
      '.....smkkkss....',
      '......ssss......',
      '................'
    ]
  },

  // Bell pepper: squat 3-lobed bright red bell pepper + green curved stem & calyx (clean 9 colors, replacing 115c noisy draft)
  bell_pepper: {
    palette: {
      S: '#8FD14F', G: '#4F9A28', D: '#295E14', // stem & calyx
      W: '#FFD2C4', H: '#F55D42', R: '#D93025', M: '#AD1C17', K: '#6E0E10'
    },
    rows: [
      '........SS......',
      '.......SG.......',
      '.....SSGGDD.....',
      '...RRGGDDGGRR...',
      '..RHHWRRMRRHRK..',
      '.RHWWWRMRRHHMRK.',
      '.RHWWRRMRRHHMRK.',
      '.RHHHRRMRRRMMRK.',
      '.RHHHRRMRRRMMRK.',
      '.RHHHRRMRRRMMRK.',
      '.KRHHRRMRRMMMRK.',
      '..KRHRRMRRMMRK..',
      '..KRRMRKRRMMRK..',
      '...KKK.KK.KKK...',
      '................',
      '................'
    ]
  },

  // Wok spatula: broad slightly curved trapezoidal silver head at upper-left, centered steel neck, warm wood grip at lower-right
  wok_spatula: {
    palette: {
      W: '#F4F7FA', L: '#CED7E0', M: '#9AA7B5', S: '#626F7D', K: '#3A434E', // steel
      C: '#D9B36C', // brass ferrule
      H: '#C77D48', B: '#96562B', D: '#5C3015' // wood handle
    },
    rows: [
      '................',
      '...WWWWWL.......',
      '..WLLLLLMMK.....',
      '.WLLLLLMMMSK....',
      '.WLLLLMMMMSSK...',
      '.SLLLMMMMSSSK...',
      '..KSSMMMSSKK....',
      '....KKMSKK......',
      '......KMSK......',
      '.......KMCK.....',
      '........KCHBD...',
      '.........KHBBD..',
      '..........KHBBD.',
      '...........KBBD.',
      '............KDD.',
      '................'
    ]
  },

  // Water spinach (通菜/空心菜): hollow pale-green stems lower-left fanning into lush layered arrowhead leaves upper-right
  water_spinach: {
    palette: {
      P: '#C9E88D', S: '#96C955', T: '#689E32', // hollow stems
      H: '#78C240', L: '#4D9B26', M: '#317318', K: '#1D4A0E' // arrowhead leaves
    },
    rows: [
      '.........MK.....',
      '........HLK..MK.',
      '.......HLLK.HLK.',
      '....MK.HLLMKHLMK',
      '...HLK.HLLLMHLMK',
      '..HLLMK.HLLMHLMK',
      '..HLLLMK.TLMHLMK',
      '..KHLLMK.STLMMK.',
      '...KTLK.PSTLMK..',
      '....PST.PSTK....',
      '...PSSTPSSTK....',
      '..PSSTPSSTK.....',
      '..PST.PSTK......',
      '.PST..STK.......',
      '.PT.............',
      '................'
    ]
  },

  // Scallion (葱): crisp white root bulb at lower-left, lime transition neck, three tubular emerald stalks upper-right
  scallion: {
    palette: {
      W: '#FFFFFF', I: '#DCE3D3', A: '#9EA892', // white bulb
      Y: '#B3DE6E', L: '#6CC03E', G: '#439425', D: '#255E14' // green tops
    },
    rows: [
      '...........GD...',
      '..........LGD...',
      '.........LGDD.GD',
      '........LGGD.LGD',
      '........LGD.LGGD',
      '.......LGGD.LGD.',
      '......LYGD.LGGD.',
      '.....LYYGDLYGD..',
      '....LYYGDLYGD...',
      '...IWYGDLYGD....',
      '..IWWYGIYGD.....',
      '..IWWWIWYD......',
      '.IWWWWIIA.......',
      '.IWWWIIA........',
      '.AAWAAA.........',
      '................'
    ]
  },

  // Ginger (姜): knobby branched buff-gold rhizome with 3 plump lobes and pale growth bud tips
  ginger: {
    palette: {
      B: '#F7E7AD', H: '#E8C782', M: '#CFA25A', S: '#A37736', K: '#6B491C'
    },
    rows: [
      '................',
      '.........BBK....',
      '........BHMMK...',
      '...BBK..BHHMK...',
      '..BHHMK.HHMMK...',
      '..BHHMMKHHMS....',
      '...KHHMMHMMSK...',
      '....BHHHHMMSK...',
      '...BHHHHHMMSKK..',
      '..BHHHHMMMSShK..'.replace('h','M'),
      '..BHHHMMK.BHMMK.',
      '..KMMSSK..BHHMK.',
      '...KKKK...KMMSSK',
      '...........KKKK.',
      '................',
      '................'
    ]
  },

  // Pineapple (菠萝): spiky green leaf crown + plump golden-amber diamond-textured fruit body
  pineapple: {
    palette: {
      L: '#82C944', G: '#4C9424', D: '#275912', // crown
      Y: '#FFE478', O: '#F0AE32', M: '#C4791B', S: '#8A4B0E', K: '#592D07' // fruit
    },
    rows: [
      '.......L..L.....',
      '.....L.GLGL.L...',
      '.....GLGGGGLG...',
      '......DGGGGD....',
      '.......DGGD.....',
      '.....KYYOOOMK...',
      '....KYOYOYOMSK..',
      '....KOYOYOYMSK..',
      '....KYOYOYOMSK..',
      '....KOYOMOYMSK..',
      '....KYOMOYOMSK..',
      '....KOMOYOMSSK..',
      '.....KMOYOMSK...',
      '......KSSSSK....',
      '................',
      '................'
    ]
  },

  // Soybean (黄豆): three plump round golden soybeans with upper-left cream highlight and dark hilum eye
  soybean: {
    palette: {
      H: '#FFF0B3', Y: '#E6BC5C', M: '#BA8830', K: '#704B14'
    },
    rows: [
      '................',
      '................',
      '.....KKKK.......',
      '....KHYYMK......',
      '....KHYKMK......',
      '....KYYMMK......',
      '.....KKKK.KKKK..',
      '.........KHYYMK.',
      '..KKKK...KHYKMK.',
      '.KHYYMK..KYYMMK.',
      '.KHYKMK...KKKK..',
      '.KYYMMK.........',
      '..KKKK..........',
      '................',
      '................',
      '................'
    ]
  },

  // Rice noodles (河粉): folded stack of wide flat silky white ho-fun ribbons with clear broad folds
  rice_noodles: {
    palette: {
      W: '#FFFFFF', L: '#EEF1EA', M: '#CFD6C9', S: '#9CA696', K: '#687364'
    },
    rows: [
      '................',
      '................',
      '....KWWWWWWK....',
      '...KWWWWWWWWK...',
      '..KWWLLLLLLMSK..',
      '..KKKWWWWWWWMK..',
      '..KWWWWWWWWLSK..',
      '.KWWLLLLLLSSKK..',
      '.KSMWWWWWWWWK...',
      '..KWWWWWWWWLLK..',
      '..KWWLLLLLLMMSK.',
      '..KLLLLMMMMSSSK.',
      '...KKKKKKKKKKK..',
      '................',
      '................',
      '................'
    ]
  },

  // Vermicelli (粉丝): figure-8 coiled skein of fine white mung-bean threads cinched with a red cord tie
  vermicelli: {
    palette: {
      W: '#FFFFFF', L: '#E2E9F0', M: '#B6C4D4', S: '#7A8B9E',
      R: '#D4422C', K: '#872215' // red tie band
    },
    rows: [
      '................',
      '....SWWWWS......',
      '...SWLWWLWS.....',
      '..SWWLWWLWWS....',
      '..SWLWWWWLWS....',
      '...SWLWWLWMS....',
      '....KRRRRRK.....',
      '....KRRRRRK.....',
      '...SWLWWLWMS....',
      '..SWLWWWWLWMS...',
      '..SWLWMLWMWMS...',
      '..SWMWSMWMWMS...',
      '...SMMSSMMSS....',
      '....SS..SSS.....',
      '................',
      '................'
    ]
  },

  // Tofu (豆腐): isometric 3/4 tender off-white tofu block with crisp top, lit left face, and shaded right face
  tofu: {
    palette: {
      W: '#FCFBF5', T: '#F2EDE0', L: '#E3DAC6', R: '#C9BEA6', S: '#9C9078', K: '#6E6350'
    },
    rows: [
      '................',
      '................',
      '......KKKK......',
      '....KKWWWWKK....',
      '..KKWWWWWWWWKK..',
      '.KWWWWTTTTTTWWK.',
      '.KWTLLLLTTTRRRK.',
      '.KLLLLLLTRRRRRK.',
      '.KLLLLLLSRRRRRK.',
      '.KLLLLLLSRRRRRK.',
      '.KLLLLLLSRRRRSK.',
      '..KKLLLLSRRSKK..',
      '....KKLLSRKK....',
      '......KKKK......',
      '................',
      '................'
    ]
  },

  // Fermented bean curd (腐乳): two overlapping warm reddish-amber Cantonese fu-yu / nam-yu cubes
  fermented_bean_curd: {
    palette: {
      H: '#F6C79E', T: '#E6956A', L: '#CC6E47', R: '#A64A2B', K: '#6B2814'
    },
    rows: [
      '................',
      '................',
      '.......KKKK.....',
      '.....KKHTTTKK...',
      '....KHTTTTTLRK..',
      '...KKLLLLLRRRK..',
      '..KHHKKLLLRRRK..',
      '.KHHHTTKKLRRSK..'.replace('S','R'),
      '.KHTTTTLRKRRK...',
      '.KLLLLLRRKKK....',
      '.KLLLLLRRRK.....',
      '.KLLLLLRRRK.....',
      '..KKLLLRRKK.....',
      '....KKKKK.......',
      '................',
      '................'
    ]
  },

  // Starch (淀粉): snowy-white fine conical starch mound (brighter & smoother than crystalline salt)
  starch: {
    palette: {
      W: '#FFFFFF', L: '#EFF4FA', M: '#D0DCE8', S: '#9AA9BC', K: '#67768A'
    },
    rows: [
      '................',
      '................',
      '................',
      '.......KK.......',
      '......KWWK......',
      '.....KWWWWK.....',
      '....KWWWWLWK....',
      '....KWWWWLLMK...',
      '...KWWWWLLMMK...',
      '..KWWWWWLLMMSK..',
      '.KWWWWWLLMMMSSK.',
      '.KLLLLMMMMSSSSK.',
      '..KKKKKKKKKKKK..',
      '................',
      '................',
      '................'
    ]
  },

  // Five-spice powder (五香粉): rich warm cinnamon-clove-anise reddish-brown spice mound
  five_spice_powder: {
    palette: {
      H: '#E39D64', L: '#C4743B', M: '#995022', S: '#703513', K: '#4A1F0A'
    },
    rows: [
      '................',
      '................',
      '................',
      '.......KK.......',
      '......KHLM......',
      '.....KHHLLK.....',
      '....KHHHLLMK....',
      '....KHHLLMMMK...',
      '...KHHHLLMMMSK..',
      '..KHHHLLLMMMSSK.',
      '.KHHLLLLMMMMSSSK',
      '.KLLMMMMMSSSSSK.',
      '..KKKKKKKKKKKK..',
      '................',
      '................',
      '................'
    ]
  },

  // Soybean meal (豆粕): coarse flaky golden-tan pressed soybean meal pile
  soybean_meal: {
    palette: {
      H: '#F2D28B', L: '#D6AA56', M: '#AD7F31', S: '#80591D', K: '#54380E'
    },
    rows: [
      '................',
      '................',
      '................',
      '................',
      '......KKKK......',
      '.....KHLLMK.....',
      '....KHHLMHMK....',
      '...KHHLLMLMSK...',
      '..KHLHLLMMLMSK..',
      '.KHHHLLMMMMLSSK.',
      '.KLLMMMSMSSSSSK.',
      '..KKKKKKKKKKKK..',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Shrimp (虾): plump curved whole raw bluish-gray prawn with segmented shell, dark eye, and coral tail fan
  shrimp: {
    palette: {
      H: '#D8E6EE', L: '#A4BCC9', M: '#718D9E', S: '#486070', K: '#283845',
      E: '#11161C', T: '#E07A56', R: '#A84B2F' // eye & coral tail/antennae
    },
    rows: [
      '.......TT.......',
      '.....TTKKK......',
      '....KKHLLMMK....',
      '...KHELLLMMMK...',
      '...KHHLLKMMMSK..',
      '....KKK.KLLMMSK.',
      '........KLLMMMK.',
      '........KSLMMK..',
      '.......KLLMMSK..',
      '......KLLMMMK...',
      '.....KSLMMKK....',
      '....KTRMMK......',
      '...KTTRRK.......',
      '...KTR.K........',
      '................',
      '................'
    ]
  },

  // Peeled shrimp (虾仁): plump curled pink-and-white peeled prawn meat with small red-orange tail tip (NOT a hollow ring)
  peeled_shrimp: {
    palette: {
      W: '#FFF3EE', H: '#FCC5B6', P: '#F08C78', M: '#CC5A49', K: '#8C3227', T: '#E34A2E'
    },
    rows: [
      '................',
      '................',
      '.....KKKKK......',
      '...KKWHHHPPK....',
      '..KWWWHHPPPMK...',
      '..KWWHHPPKPMK...',
      '..KWWWHPKKPMMK..',
      '...KKKK..KWHPMK.',
      '........KWWHPMK.',
      '.......KWWPPMMK.',
      '.....KKWHPPMMK..',
      '....KTTHPMMMK...',
      '...KTTTKMMKK....',
      '....KKK.........',
      '................',
      '................'
    ]
  },

  // Shrimp paste (虾酱): squat glazed ceramic/glass jar with open mouth showing rich purplish-mauve Cantonese ha-jeung paste
  shrimp_paste: {
    palette: {
      R: '#EAE3DC', G: '#C2B7AC', S: '#8A7E73', K: '#524840', // ceramic/glass jar
      H: '#DFA8B8', P: '#B57488', D: '#82495B' // savory mauve shrimp paste
    },
    rows: [
      '................',
      '................',
      '....KKKKKKKK....',
      '...KRHPPPDDGK...',
      '...KRHHPPPDGK...',
      '....KKKKKKKK....',
      '...KRRGGGGSSK...',
      '..KRRRGGGGSSSK..',
      '..KRHHPDPPGSSK..',
      '..KRPPPPDDGSSK..',
      '..KRPPDDDDGSSK..',
      '..KRRGGGGGGSSK..',
      '...KGGGGSSSSK...',
      '....KKKKKKKK....',
      '................',
      '................'
    ]
  },

  // Soy sauce mash (酱醅): wide rustic terracotta crock filled with chunky dark amber-brown fermented bean-wheat mash
  soy_sauce_mash: {
    palette: {
      B: '#E0A862', L: '#A86834', M: '#75421C', D: '#4A260D', // mash & bean flecks
      C: '#C46D48', T: '#96492B', S: '#6B2F19', K: '#421A0C'  // terracotta crock
    },
    rows: [
      '................',
      '................',
      '...KKKKKKKKKK...',
      '..KCLBLMMBLMTK..',
      '..KCMBLMBMLDMK..',
      '..KCTMMMMDDDTK..',
      '..KCCCCCCCCSTK..',
      '..KCCTTTTTTSTK..',
      '..KCCTTTTTSSSK..',
      '..KCCTTTTTSSSK..',
      '..KCCTTTTTSSSK..',
      '...KCTTTTTSSK...',
      '....KSSSSSSK....',
      '.....KKKKKK.....',
      '................',
      '................'
    ]
  },

  // Minced pork (猪肉馅): chunky hand-chopped rose-pink pork mince mound with white fat flecks (grounded in fd:minced_beef)
  minced_pork: {
    palette: {
      W: '#FDE8E6', H: '#F5A8A4', P: '#DE7170', M: '#B3494B', K: '#73262A'
    },
    rows: [
      '................',
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKHPWHPPKK...',
      '..KHPPWPHHPPMK..',
      '.KHPWHPPMPWHPMK.',
      '.KPPPHPMHPPHPPMK',
      '.KHWPPPMHPPWPMMK',
      '.KPPMMPPPMPPMMMK',
      '..KPMMMPMMMPMMK.',
      '...KKKKKKKKKKK..',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Raw Cantonese sausage (腊肠胚): twin linked fresh rose-pink uncured pork sausages with white fat cubes & hemp string loop
  raw_cantonese_sausage: {
    palette: {
      S: '#E3CCA4', T: '#9E8259', // hemp string
      W: '#FCE8E6', H: '#F0A5A3', P: '#CF6F72', M: '#9E474C', K: '#66262B'
    },
    rows: [
      '.........SS.....',
      '........STTS....',
      '.......ST..TS...',
      '......ST...TS...',
      '.....KKK...KKK..',
      '....KHWK..KHWK..',
      '....KHPK..KHPK..',
      '...KHWK..KHWPK..',
      '...KHPK..KHPMK..',
      '..KHWPK..KWPMK..',
      '..KHPMK..KPMK...',
      '..KWPMK..KPMK...',
      '..KPMK...KMK....',
      '...KK...........',
      '................',
      '................'
    ]
  }
};

for (const [id, spec] of Object.entries(SPRITES)) {
  renderGrid(path.join(OUT, `${id}.png`), spec.palette, spec.rows);
}
console.log('Generated Batch A+B sprites:', 11 + Object.keys(SPRITES).length);

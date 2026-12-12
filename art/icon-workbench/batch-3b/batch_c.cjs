'use strict';
const path = require('path');
const { renderGrid } = require('./png16.cjs');

const OUT = path.join(__dirname, 'out');

const SPRITES = {
  // Whole raw goose: plump 3/4 plucked waterfowl torso, folded wing contour, two drumsticks with white bone tips
  raw_goose: {
    palette: {
      B: '#FFFFFF', G: '#BCC6D0', // bone tips
      W: '#FDECE4', H: '#F2C9B8', M: '#D4A190', S: '#A37162', K: '#694137'
    },
    rows: [
      '................',
      '.....KKKKKK.....',
      '...KKWWHHHMKK...',
      '..KWWHHHHHHMMK..',
      '.KWWHHHKKHHHMMK.',
      '.KWHHHKWWKHHMMK.',
      '.KWHHHKHHMMSSMK.',
      '.KWHHHHMMSSSSMK.',
      '.KMHHHHMMMMSSKK.',
      '..KMMMMKMMSSKKB.',
      '..KMMSSKKSSKGBB.',
      '...KSSSKB.KKGB..',
      '....KKGBB.......',
      '......BB........',
      '................',
      '................'
    ]
  },

  // Raw roast goose blank: same plump whole-goose silhouette glazed in amber five-spice maltose-vinegar marinade
  raw_roast_goose: {
    palette: {
      B: '#FFFDF7', G: '#C7BFA8',
      W: '#FAD89E', H: '#E3A354', M: '#BA732A', S: '#8A4B14', K: '#522807'
    },
    rows: [
      '................',
      '.....KKKKKK.....',
      '...KKWWHHHMKK...',
      '..KWWHHHHHHMMK..',
      '.KWWHHHKKHHHMMK.',
      '.KWHHHKWWKHHMMK.',
      '.KWHHHKHHMMSSMK.',
      '.KWHHHHMMSSSSMK.',
      '.KMHHHHMMMMSSKK.',
      '..KMMMMKMMSSKKB.',
      '..KMMSSKKSSKGBB.',
      '...KSSSKB.KKGB..',
      '....KKGBB.......',
      '......BB........',
      '................',
      '................'
    ]
  },

  // Whole roast goose: glossy dark Cantonese mahogany-amber crispy skin with bright oil glaze highlight
  roast_goose: {
    palette: {
      B: '#FFF8EB', G: '#C9B89D',
      W: '#FFD78A', H: '#E06B28', M: '#B03E12', S: '#7D2308', K: '#471003'
    },
    rows: [
      '................',
      '.....KKKKKK.....',
      '...KKWWHHHMKK...',
      '..KWWHHHHHHMMK..',
      '.KWWHHHKKHHHMMK.',
      '.KWHHHKWWKHHMMK.',
      '.KWHHHKHHMMSSMK.',
      '.KWHHHHMMSSSSMK.',
      '.KMHHHHMMMMSSKK.',
      '..KMMMMKMMSSKKB.',
      '..KMMSSKKSSKGBB.',
      '...KSSSKB.KKGB..',
      '....KKGBB.......',
      '......BB........',
      '................',
      '................'
    ]
  },

  // Raw roast chicken blank: more compact plump chicken torso glazed in golden honey-soy five-spice marinade
  raw_roast_chicken: {
    palette: {
      B: '#FFFFFF', G: '#C7C1B2',
      W: '#FCE3AF', H: '#E6B265', M: '#BE843B', S: '#8C581E', K: '#57320C'
    },
    rows: [
      '................',
      '................',
      '.....KKKKK......',
      '...KKWWHHHKK....',
      '..KWWHHHHHHMK...',
      '..KWHHKKHHHMMK..',
      '..KWHKWHKHHSMK..',
      '..KWHHHHMMSSMK..',
      '..KMHHHMMMSSKK..',
      '...KMMMKMSSKKB..',
      '...KMSSKKSKGBB..',
      '....KSSKB.KGB...',
      '.....KGBB.......',
      '......BB........',
      '................',
      '................'
    ]
  },

  // Whole roast chicken: plump golden-amber roasted chicken with crispy skin highlight
  roast_chicken: {
    palette: {
      B: '#FFF9ED', G: '#CBBBA2',
      W: '#FFE89C', H: '#EEA338', M: '#C26E1A', S: '#8A440B', K: '#4F2204'
    },
    rows: [
      '................',
      '................',
      '.....KKKKK......',
      '...KKWWHHHKK....',
      '..KWWHHHHHHMK...',
      '..KWHHKKHHHMMK..',
      '..KWHKWHKHHSMK..',
      '..KWHHHHMMSSMK..',
      '..KMHHHMMMSSKK..',
      '...KMMMKMSSKKB..',
      '...KMSSKKSKGBB..',
      '....KSSKB.KGB...',
      '.....KGBB.......',
      '......BB........',
      '................',
      '................'
    ]
  },

  // Raw goose meat: rich ruby-red waterfowl breast fillet with pale creamy skin/fat cap along upper-left curve
  raw_goose_meat: {
    palette: {
      F: '#FFF5E4', C: '#E3C5A6', // skin/fat rim
      H: '#F28B85', R: '#D6524E', M: '#A63030', K: '#631719'
    },
    rows: [
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKFFFFCCKK...',
      '..KFFFCCCHHRRK..',
      '.KFFCCCHHHRRRMK.',
      '.KFCCCHHRRHRRMK.',
      '.KFCCHHRRRRRMMK.',
      '.KCHHRRRRRRMMMK.',
      '..KHRRRRRMMMMK..',
      '..KRRRRMMMMMKK..',
      '...KMMMMMMMKK...',
      '....KKKKKKK.....',
      '................',
      '................',
      '................'
    ]
  },

  // Cooked goose meat: clean 7-color roasted goose fillet/drumstick piece (replaces 74-color noisy icon)
  cooked_goose_meat: {
    palette: {
      W: '#FFE29E', G: '#E38A3B', R: '#B5531B', D: '#82320C', // crispy roast skin
      M: '#9E5A40', S: '#733B28', K: '#471B0A' // juicy dark goose meat
    },
    rows: [
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKWWWGGGKK...',
      '..KWWGGGGGRRRK..',
      '.KWWGGGRRRRRRDK.',
      '.KWGGRRRRMMMRDK.',
      '.KGRRRRMMMMSSDK.',
      '.KRRRMMMMMSSSDK.',
      '..KRMMMMSSSSDK..',
      '..KMMMSSSSSDKK..',
      '...KDDDDDDDKK...',
      '....KKKKKKK.....',
      '................',
      '................',
      '................'
    ]
  },

  // Raw char siu blank: diagonal pork strip coated in crimson-brown nam-yu & maltose marinade
  raw_char_siu: {
    palette: {
      W: '#FAD0C4', H: '#E8836B', R: '#C74E3A', M: '#962E20', K: '#5C160E'
    },
    rows: [
      '................',
      '.........KKKK...',
      '........KHWRRK..',
      '.......KHWWRRMK.',
      '......KHHRRRRMK.',
      '.....KHWWRRRMMK.',
      '....KHHRRRRMMK..',
      '...KHWWRRRMMK...',
      '..KHHRRRRMMK....',
      '.KHHWRRRMMK.....',
      '.KHRRRRMMK......',
      '.KRRRMMMK.......',
      '..KMMMMK........',
      '...KKKK.........',
      '................',
      '................'
    ]
  },

  // Whole char siu: clean 7-color caramelized honey-glazed Cantonese BBQ pork strip with charred tips (replaces 68c noisy icon)
  char_siu: {
    palette: {
      W: '#FFE0B8', H: '#F06A3E', R: '#C43520', M: '#8C1D12', C: '#4A100D', K: '#2B0807'
    },
    rows: [
      '................',
      '.........KKKK...',
      '........KCCRRK..',
      '.......KCHWRRMK.',
      '......KHWHRRRMK.',
      '.....KHHWRRRMMK.',
      '....KHHHRRRMMCK.',
      '...KHHWRRRMMCK..',
      '..KHHHRRRMMK....',
      '.KCHWRRMMCK.....',
      '.KCRRMMCCK......',
      '.KCCMMCCK.......',
      '..KCCCCK........',
      '...KKKK.........',
      '................',
      '................'
    ]
  },

  // Raw crispy roast pork blank: 3/4 layered pork belly block with pale scored skin top + fat & spiced pink meat layers
  raw_crispy_roast_pork: {
    palette: {
      S: '#FCF3E1', T: '#DFCCA8', // scored pale skin
      F: '#FFF2F0', // white fat band
      P: '#E38480', M: '#B55352', K: '#6B282A'
    },
    rows: [
      '................',
      '................',
      '......KKKK......',
      '....KKSSSSKK....',
      '..KKSTSSSTSSKK..',
      '.KSSTSSSSSTSSSK.',
      '.KTTSSTTTTSSSTK.',
      '.KFFFFTTTTFFFFK.',
      '.KPPPPFFFFMMMMK.',
      '.KPPPPPPPPMMMMK.',
      '.KFFFFPPPPFFFFK.',
      '..KPPPMMMMMMMK..',
      '....KKPMMMKK....',
      '......KKKK......',
      '................',
      '................'
    ]
  },

  // Whole crispy roast pork: 3/4 siu-yuk slab with golden blistered crackling crust + layered white fat & juicy roast pork
  crispy_roast_pork: {
    palette: {
      Y: '#FFE896', G: '#ECA834', B: '#B86E16', // crackling golden crust
      F: '#FAF0E6', // fat layer
      P: '#C97B6B', M: '#965145', K: '#54271D'
    },
    rows: [
      '................',
      '................',
      '......KKKK......',
      '....KKYGYGKK....',
      '..KKGYGYGYGYKK..',
      '.KYGYGBGYGBGYGK.',
      '.KBGGYGBBGGYGBK.',
      '.KFFFFBBBBFFFFK.',
      '.KPPPPFFFFMMMMK.',
      '.KPPPPPPPPMMMMK.',
      '.KFFFFPPPPFFFFK.',
      '..KPPPMMMMMMMK..',
      '....KKPMMMKK....',
      '......KKKK......',
      '................',
      '................'
    ]
  },

  // Roast goose portion: shallow porcelain plate holding 4 glossy mahogany roast-goose slices + fresh green garnish
  roast_goose_portion: {
    palette: {
      P: '#F7F9FB', L: '#CBD4DF', D: '#7A8694', E: '#495461', // porcelain plate
      W: '#FFE0A3', H: '#D96426', M: '#A33810', K: '#5E1A05', // mahogany goose slices + tender meat
      T: '#C48B6A', G: '#5AB536' // meat underside & green garnish
    },
    rows: [
      '................',
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKWHMWHMK....',
      '..KPPKHTKHTMKG..',
      '.KPPLKWHMWHMTGK.',
      '.KPLLKHTMKHTMMK.',
      '.KPLLKTMMKTMMKP.',
      '.KPLLLKKKKKKKKP.',
      '..KPLLLLLLLLLPK.',
      '...KDDDDDDDDDK..',
      '....EEEEEEEEEE..'.slice(0,16),
      '................',
      '................',
      '................'
    ]
  },

  // Roast chicken portion: shallow porcelain plate holding 4 golden-skin Cantonese roast-chicken pieces + scallion accent
  roast_chicken_portion: {
    palette: {
      P: '#F7F9FB', L: '#CBD4DF', D: '#7A8694', E: '#495461',
      W: '#FFF0AD', H: '#ECA435', M: '#BA6D18', K: '#6E3908',
      T: '#F0DFC8', G: '#5AB536'
    },
    rows: [
      '................',
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKWHMWHMK....',
      '..KPPKHTKHTMKG..',
      '.KPPLKWHMWHMTGK.',
      '.KPLLKHTMKHTMMK.',
      '.KPLLKTMMKTMMKP.',
      '.KPLLLKKKKKKKKP.',
      '..KPLLLLLLLLLPK.',
      '...KDDDDDDDDDK..',
      '....EEEEEEEEEE..'.slice(0,16),
      '................',
      '................',
      '................'
    ]
  },

  // Crispy roast pork portion: shallow plate with 3-layer crackling siu-yuk cubes (golden crust + white fat + roast pork)
  crispy_roast_pork_portion: {
    palette: {
      P: '#F7F9FB', L: '#CBD4DF', D: '#7A8694', E: '#495461',
      Y: '#FFE794', G: '#E39E2B', F: '#FFF6EE', M: '#BA6E60', K: '#612F26',
      C: '#5AB536'
    },
    rows: [
      '................',
      '................',
      '................',
      '....KKKKKKKK....',
      '...KYGYKKYGYK...',
      '..KPKFFKPKFFKC..',
      '.KPLKMMKGYKMMCK.',
      '.KPLKKKKFFKKKKP.',
      '.KPLLYGYKMMKLLP.',
      '.KPLLKFFKKKKLLP.',
      '..KPLKMMKLLLLPK.',
      '...KDDDDDDDDDK..',
      '....EEEEEEEEEE..'.slice(0,16),
      '................',
      '................',
      '................'
    ]
  },

  // Char siu portion: shallow plate with overlapping caramelized red-glazed BBQ pork slices + scallion garnish
  char_siu_portion: {
    palette: {
      P: '#F7F9FB', L: '#CBD4DF', D: '#7A8694', E: '#495461',
      W: '#FFD9BD', R: '#DF482B', M: '#A62416', T: '#D98E73', K: '#57110B',
      G: '#5AB536'
    },
    rows: [
      '................',
      '................',
      '................',
      '.....KKKKKK.....',
      '...KKWRMWRMK....',
      '..KPPKRTKRTMKG..',
      '.KPPLKWRMWRMTGK.',
      '.KPLLKRTMKRTMMK.',
      '.KPLLKTTMKTTMKP.',
      '.KPLLLKKKKKKKKP.',
      '..KPLLLLLLLLLPK.',
      '...KDDDDDDDDDK..',
      '....EEEEEEEEEE..'.slice(0,16),
      '................',
      '................',
      '................'
    ]
  },

  // Stuffed bell pepper (酿彩椒): shallow white dish with two halved bell-pepper cups (red & gold) crowned with savory browned pork mince
  stuffed_bell_pepper: {
    palette: {
      P: '#F7F9FB', L: '#C8D2DC', D: '#758290', // dish
      M: '#E8A89A', B: '#B56552', S: '#7D3B2C', // browned pork filling
      G: '#5EC238', // scallion dot
      H: '#FF7052', R: '#D62E22', K: '#6E1412', // red pepper cup
      Y: '#FFD65C', O: '#E39622' // golden-orange pepper cup
    },
    rows: [
      '................',
      '................',
      '................',
      '...KKKK..KKKK...',
      '..KMBGMKKMBGMK..',
      '.KHRBBSKKYOBBSK.',
      '.KHHHRRKKYYYOOOK'.slice(0,16),
      '.KHHHRRKKYYYOOK.',
      '.PPRRRRKKOOOOOPP'.slice(0,16),
      '.PLKKKKLLKKKKLP.',
      '..PLLLLLLLLLLP..',
      '...DDDDDDDDDD...',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Crispy rice (锅巴): curved golden-amber scorched claypot rice crust with distinct toasted rice-grain clusters
  crispy_rice: {
    palette: {
      W: '#FFF3B8', Y: '#F5CB64', G: '#D69832', M: '#A66518', K: '#633508'
    },
    rows: [
      '................',
      '................',
      '....KKKKKKKK....',
      '..KKWYWWYWYGKK..',
      '.KWYYWYYYWYYGMK.',
      '.KWYGWYGYWYGMMK.',
      '.KYYYWYWWYYGMMK.',
      '.KGYWYYGYYGGMMK.',
      '..KGGYYGYYGGMMK.',
      '..KMGGGGGGGMMMK.',
      '...KMMMMMMMMKK..',
      '....KKKKKKKK....',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Beef chow fun (干炒牛河): clean 11-color wide soy-glazed ho-fun ribbons, dark seared beef slices, white sprouts & green scallion on white plate
  beef_chow_fun: {
    palette: {
      P: '#F7F9FB', L: '#C9D2DC', D: '#6E7B8A', // plate
      H: '#F5CA7E', N: '#D49642', S: '#A36622', // soy-glazed wide ho-fun ribbons
      B: '#7A3B20', K: '#4A1F0E', // seared beef slices
      W: '#FFFDF7', G: '#5BB836', E: '#2F7318'  // bean sprouts & scallion
    },
    rows: [
      '................',
      '................',
      '....DDDDDDDD....',
      '..DDPPPPPPPPDD..',
      '.DPPHHNNBBNNPPD.',
      '.DPHHHGGBBKHNPD.',
      '.DPNNEEWWHHHNPD.',
      '.DPBBKHHNNSSNPD.',
      '.DPBBKHNNGGSNPD.',
      '.DLPNNSSWWHSSLD.',
      '..DLSSSSSSSSLD..',
      '...DDLLLLLLDD...',
      '.....DDDDDD.....',
      '................',
      '................',
      '................'
    ]
  },

  // Cantonese sausage claypot rice (腊味煲仔饭): clean 11-color rustic dark claypot holding soy-drizzled white rice, ruby sausage slices & greens
  cantonese_sausage_claypot_rice: {
    palette: {
      C: '#9E5A38', T: '#6E381E', K: '#3D1C0D', // dark claypot rim & body
      W: '#FFFDF7', I: '#E6DEC8', S: '#B87A38', // fluffy rice & sweet soy drizzle
      F: '#FFD6D4', R: '#CF3832', M: '#8C1B18', // lap-cheong sausage slices
      G: '#68C43E', E: '#357D1B'  // choy sum greens
    },
    rows: [
      '................',
      '................',
      '....KKKKKKKK....',
      '..KKCCCCCCCCKK..',
      '.KCWWWRFWWGGECTK',
      '.KCWWRFMWRFGECTK',
      '.KCWISSWWMRWWCTK',
      '.KCIWWRFWSIWWCTK',
      '.KCTIIIIIIIIICTK',
      '.KCTTTCCCCCTTTK.',
      '..KTTTTTTTTTTK..',
      '...KKKKKKKKKK...',
      '................',
      '................',
      '................',
      '................'
    ]
  }
};

for (const [id, spec] of Object.entries(SPRITES)) {
  renderGrid(path.join(OUT, `${id}.png`), spec.palette, spec.rows);
}
console.log('Generated Batch C sprites:', Object.keys(SPRITES).length);

'use strict';
const fs = require('fs');
const path = require('path');
const { renderGrid } = require('./png16.cjs');

const OUT = path.join(__dirname, 'out');

const REFINED = {
  // Exact 16x16 bottle geometry matching soy_sauce / cooking_oil / maltose (bulbous bottom rows 6..14, cols 4..11 -> 3..12), with crimson-gold Cantonese oyster-sauce label band
  oyster_sauce: {
    palette: {
      c: '#D69E63', d: '#9C6635', k: '#5E391B', // cork
      W: '#F0F7FC', G: '#B8D0E4', B: '#7C9BB5', S: '#4A647D', // glass rim & walls
      H: '#5C3724', M: '#381E12', D: '#211008', // rich dark oyster sauce
      R: '#CC2E24', A: '#8F1B14', Y: '#F5CA4E'  // red & gold label band
    },
    rows: [
      '................',
      '......kccdk.....',
      '.....SGcccdS....',
      '......SGBBS.....',
      '......SWGBS.....',
      '....SSWGHMBSS...',
      '...SWGHHMMMDSS..',
      '...SWHMMMMMMDS..',
      '...SRRRYYYRRAS..',
      '...SRYYYYYRRAS..',
      '...SWHMMMMMMDS..',
      '...SWGHMMMMMDS..',
      '....SWGMMMMDSS..',
      '.....SSDDDDSS...',
      '.......SSSS.....',
      '................'
    ]
  },

  // Whole poultry family: diagonal Mojang mc:chicken / mc:cooked_chicken style!
  // Plump rounded back/breast upper-right, smooth soft-shaded wing & thigh fold (NO dark inner eye-ring!), two bone-tipped drumsticks lower-left
  raw_goose: {
    palette: {
      B: '#FFFFFF', G: '#B8C2CC', // bone tips
      W: '#FFF0E8', H: '#F4CFC0', M: '#D9AA98', S: '#AD7B6B', D: '#855648', K: '#5E382E'
    },
    rows: [
      '................',
      '......KKKKKK....',
      '....KKWWWHHHKK..',
      '...KWWHHHHHHHMK.',
      '..KWWHHHHHHHHHMK',
      '..KWHHHMMMHHHHMK',
      '..KWHHMSSSMHHMMK',
      '..KWHMSSSSMMSSMK',
      '.KWHMHHMMSSSSSMK',
      '.BKHMMKWHHSSSDKK',
      'BBGKKKBKMMSSDKK.',
      '.BG..BBGKSSSKK..',
      '......BG.KKKK...',
      '................',
      '................',
      '................'
    ]
  },

  raw_roast_goose: {
    palette: {
      B: '#FFFDF7', G: '#C4BBA6',
      W: '#FCE0AA', H: '#E6AA5C', M: '#C27E33', S: '#96571B', D: '#6E3B0E', K: '#4A2406'
    },
    rows: [
      '................',
      '......KKKKKK....',
      '....KKWWWHHHKK..',
      '...KWWHHHHHHHMK.',
      '..KWWHHHHHHHHHMK',
      '..KWHHHMMMHHHHMK',
      '..KWHHMSSSMHHMMK',
      '..KWHMSSSSMMSSMK',
      '.KWHMHHMMSSSSSMK',
      '.BKHMMKWHHSSSDKK',
      'BBGKKKBKMMSSDKK.',
      '.BG..BBGKSSSKK..',
      '......BG.KKKK...',
      '................',
      '................',
      '................'
    ]
  },

  roast_goose: {
    palette: {
      B: '#FFF8EB', G: '#C7B59B',
      W: '#FFDC94', H: '#E36F2A', M: '#BA4416', S: '#8C2A0B', D: '#631A06', K: '#3D0D02'
    },
    rows: [
      '................',
      '......KKKKKK....',
      '....KKWWWHHHKK..',
      '...KWWHHHHHHHMK.',
      '..KWWHHHHHHHHHMK',
      '..KWHHHMMMHHHHMK',
      '..KWHHMSSSMHHMMK',
      '..KWHMSSSSMMSSMK',
      '.KWHMHHMMSSSSSMK',
      '.BKHMMKWHHSSSDKK',
      'BBGKKKBKMMSSDKK.',
      '.BG..BBGKSSSKK..',
      '......BG.KKKK...',
      '................',
      '................',
      '................'
    ]
  },

  raw_roast_chicken: {
    palette: {
      B: '#FFFFFF', G: '#C7C1B2',
      W: '#FCE6B6', H: '#E8B66B', M: '#C48A40', S: '#965F22', D: '#6E4112', K: '#4A2908'
    },
    rows: [
      '................',
      '................',
      '......KKKKK.....',
      '....KKWWHHHKK...',
      '...KWWHHHHHHMK..',
      '...KWHHMMHHHHMK.',
      '...KWHMSSMHHMMK.',
      '..KWHMSSSSMSSMK.',
      '..BKHMMWHHSSDKK.',
      '.BBGKKBKMMSSKK..',
      '..BG..BBGKSSK...',
      '.......BG.KK....',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  roast_chicken: {
    palette: {
      B: '#FFF9ED', G: '#CBBBA2',
      W: '#FFEB9E', H: '#F0A83A', M: '#C7741C', S: '#964C0E', D: '#6B3107', K: '#451C03'
    },
    rows: [
      '................',
      '................',
      '......KKKKK.....',
      '....KKWWHHHKK...',
      '...KWWHHHHHHMK..',
      '...KWHHMMHHHHMK.',
      '...KWHMSSMHHMMK.',
      '..KWHMSSSSMSSMK.',
      '..BKHMMWHHSSDKK.',
      '.BBGKKBKMMSSKK..',
      '..BG..BBGKSSK...',
      '.......BG.KK....',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Raw goose meat: diagonal tapered waterfowl leg/breast cut with pale skin ridge & rich ruby-red meat + small bone knuckle tip lower-right
  raw_goose_meat: {
    palette: {
      B: '#FFFFFF', G: '#C9C2BA', // knuckle bone tip
      F: '#FFF3DE', C: '#E3C3A3', // pale goose skin ridge
      H: '#F28883', R: '#D64E4A', M: '#A62D2D', K: '#611517'
    },
    rows: [
      '................',
      '....KKKKK.......',
      '..KKFFFFCKK.....',
      '.KFFFCCCHHRK....',
      '.KFCCCHHHRRMK...',
      '.KFCCHHRRRRMMK..',
      '.KCHHRRRRRRMMK..',
      '..KHRRRRRMMMMK..',
      '..KRRRRMMMMMK...',
      '...KMMMMMMKKK...',
      '....KKKKKKKGBK..',
      '..........KGBBK.',
      '...........KBBK.',
      '............KK..',
      '................',
      '................'
    ]
  },

  // Cooked goose meat: matching diagonal roasted goose leg/thigh with crispy mahogany-amber skin & bone tip (replaces 74c noisy icon)
  cooked_goose_meat: {
    palette: {
      B: '#FFFDF7', G: '#C7B9A5',
      W: '#FFE29C', H: '#E38435', R: '#B54B18', M: '#85300C', S: '#5E2007', K: '#3B1103'
    },
    rows: [
      '................',
      '....KKKKK.......',
      '..KKWWWWHKK.....',
      '.KWWWHHHHHRK....',
      '.KWHHHHHHRRMK...',
      '.KWHHHRRRRRMMK..',
      '.KHHHRRRRRMMMK..',
      '..KRRRRRMMMMMK..',
      '..KRRRMMMMSSK...',
      '...KMMMMSSKKK...',
      '....KKKKKKKGBK..',
      '..........KGBBK.',
      '...........KBBK.',
      '............KK..',
      '................',
      '................'
    ]
  },

  // Rice noodles (河粉): continuous sweeping folded flat white ho-fun ribbons
  rice_noodles: {
    palette: {
      W: '#FFFFFF', L: '#F2F4EE', M: '#D6DDD0', S: '#A3AE9D', K: '#6C7868'
    },
    rows: [
      '................',
      '................',
      '.....KKKKKKK....',
      '...KKWWWWWWWKK..',
      '..KWWWWWWLLLLMK.',
      '..KWLLLLMMMMSSK.',
      '...KKKWWWWWWWWK.',
      '..KKWWWWWWWWLLK.',
      '.KWWWWWWLLLLMSK.',
      '.KWLLLLMMMMSSKK.',
      '..KKWWWWWWWWLK..',
      '..KWWWWLLLLMMK..',
      '...KMMMMSSSSK...',
      '....KKKKKKKK....',
      '................',
      '................'
    ]
  },

  // Soybean (黄豆): three cozy plump smooth golden soybeans (no dark center dice-holes!)
  soybean: {
    palette: {
      H: '#FFF2B8', Y: '#ECC260', M: '#C28E32', S: '#96681E', K: '#63410E'
    },
    rows: [
      '................',
      '................',
      '.....KKKK.......',
      '....KHHYYK......',
      '....KHYYMK......',
      '....KYMMSK.KKKK.',
      '...KKKKKK.KHHYYK',
      '..KHHYYK..KHYYMK',
      '..KHYYMK..KYMMSK',
      '..KYMMSK...KKKK.',
      '...KKKK.........',
      '................',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Beef chow fun (干炒牛河): round 3/4 white porcelain plate piled with wide soy-glazed ho-fun ribbons, dark seared beef, sprouts & scallion
  beef_chow_fun: {
    palette: {
      P: '#F7F9FB', L: '#CBD4DE', D: '#717E8C', E: '#48525E', // round porcelain plate
      H: '#F7CE83', N: '#D99A44', S: '#A86920', // wide ho-fun ribbons
      B: '#7D3B1E', K: '#4D200D', // tender seared beef
      W: '#FFFFFF', G: '#5CC238', C: '#317819'  // sprouts & scallion
    },
    rows: [
      '................',
      '.....DDDDDD.....',
      '...DDPPPPPPDD...',
      '..DPPHHBBNNPPD..',
      '.DPPHHBBKHNNPPD.',
      '.DPHNNGGWWHHNPD.',
      '.DPNNCCWWBBKHPD.',
      '.DPSSNBBKHHNNPD.',
      '.DLPSSNGGHNSSLD.',
      '..DLPSSSSSSSLD..',
      '...DDLLLLLLDD...',
      '.....EEEEEE.....',
      '................',
      '................',
      '................',
      '................'
    ]
  },

  // Cantonese sausage claypot rice (腊味煲仔饭): round 3/4 dark terracotta claypot (with side handles!) cradling fluffy soy-drizzled rice, ruby sausage slices & choy sum
  cantonese_sausage_claypot_rice: {
    palette: {
      H: '#B86E48', C: '#965030', T: '#6B341B', K: '#3D1B0C', // claypot & handles
      W: '#FFFDF7', I: '#E6DEC8', S: '#BD7C38', // rice & sweet soy glaze
      F: '#FFDAD8', R: '#D43832', M: '#8F1B18', // Cantonese sausage slices
      G: '#68C73E', E: '#347D1A'  // choy sum greens
    },
    rows: [
      '................',
      '.....KKKKKK.....',
      '...KKHHHHHHKK...',
      '..KCHWWRFWWGCK..',
      '.KKCWRFMWRFGECK.',
      'KHCWWISSWMRGECTK',
      '.KTCWWRFWSIWWCT.',
      '.KTCIIIIIIIIITK.',
      '..KTCCCCCCCCCTK.',
      '..KTTTTTTTTTTK..',
      '...KKKKKKKKKK...',
      '................',
      '................',
      '................',
      '................',
      '................'
    ]
  }
};

for (const [id, spec] of Object.entries(REFINED)) {
  renderGrid(path.join(OUT, `${id}.png`), spec.palette, spec.rows);
}
console.log('Refined pass-2 sprites:', Object.keys(REFINED).length);

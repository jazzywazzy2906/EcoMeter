(() => {
  'use strict';

  const DAYS_PER_YEAR = 365;
  const HOURS_PER_YEAR = 8760;
  const SUSTAINABLE_TONNES_PER_YEAR = 2.0;

  const AC_TYPES = {
    STANDARD_1_5_TON: { label: '1.5-Ton Standard', kwhPerHour: 1.5 },
    INVERTER_5_STAR: { label: '5-Star Inverter', kwhPerHour: 1.0 },
    ECO_MODE: { label: 'Eco + Fan Assist', kwhPerHour: 0.75 }
  };

  const FAN_TYPES = {
    STANDARD_70W: { label: 'Standard Fan', watts: 70 },
    BLDC_28W: { label: 'BLDC Eco Fan', watts: 28 }
  };

  const BULB_TYPES = {
    LED_10W: { label: '10W LED', watts: 10 },
    ECO_LED_7W: { label: '7W Eco LED', watts: 7 },
    CFL_18W: { label: '18W CFL', watts: 18 }
  };

  const CAR_FUELS = {
    PETROL: { label: 'Petrol', kgPerKm: 0.15 },
    DIESEL: { label: 'Diesel', kgPerKm: 0.17 },
    EV: { label: 'Electric (EV)', kgPerKm: 0.08 }
  };

  const BIKE_FUELS = {
    PETROL: { label: 'Petrol', kgPerKm: 0.05 },
    EV: { label: 'Electric (EV)', kgPerKm: 0.02 }
  };

  const DIET_TYPES = {
    EXCLUDED: { label: 'Off', annualKg: 0 },
    VEGETARIAN: { label: 'Vegetarian', annualKg: 1100 },
    MIXED: { label: 'Mixed', annualKg: 1800 },
    HEAVY_MEAT: { label: 'Heavy Meat', annualKg: 2800 }
  };

  const GRID_PRESETS = [
    { region: 'India (Default)', factor: 0.675 },
    { region: 'Global Avg', factor: 0.475 },
    { region: 'China', factor: 0.555 },
    { region: 'Australia', factor: 0.550 },
    { region: 'USA', factor: 0.386 },
    { region: 'EU Avg', factor: 0.251 },
    { region: 'UK', factor: 0.207 },
    { region: 'France', factor: 0.056 }
  ];

  const CATEGORY_META = {
    AC: { label: 'Air Conditioners', colorVar: '--cat-ac' },
    FANS: { label: 'Ceiling & Room Fans', colorVar: '--cat-fans' },
    BULBS: { label: 'LED Bulbs', colorVar: '--cat-bulbs' },
    VEHICLES: { label: 'Cars & Bikes', colorVar: '--cat-vehicles' },
    PUBLIC_TRANSPORT: { label: 'Public Transport', colorVar: '--cat-transit' },
    FLIGHTS: { label: 'Flights', colorVar: '--cat-flights' },
    CLOTHES: { label: 'Clothes & Wardrobe', colorVar: '--cat-clothes' },
    DIET: { label: 'Diet Footprint', colorVar: '--cat-diet' }
  };

  const STEPPER_LIMITS = {
    acCount: { min: 0, max: 6, singular: 'unit', plural: 'units' },
    fanCount: { min: 0, max: 10, singular: 'fan', plural: 'fans' },
    bulbCount: { min: 0, max: 30, singular: 'bulb', plural: 'bulbs' },
    carCount: { min: 0, max: 4, singular: 'car', plural: 'cars' },
    bikeCount: { min: 0, max: 4, singular: 'bike', plural: 'bikes' },
    tShirtsPerYear: { min: 0, max: 50, singular: '/yr', plural: '/yr' },
    jeansPerYear: { min: 0, max: 20, singular: '/yr', plural: '/yr' },
    jacketsShoesPerYear: { min: 0, max: 15, singular: '/yr', plural: '/yr' }
  };

  const DEFAULT_INPUT = {
    gridEmissionFactor: 0.675,
    acCount: 1,
    acHoursPerDay: 6,
    acType: 'STANDARD_1_5_TON',
    fanCount: 2,
    fanHoursPerDay: 10,
    fanType: 'STANDARD_70W',
    bulbCount: 6,
    bulbHoursPerDay: 6,
    bulbType: 'LED_10W',
    carCount: 1,
    carKmPerDay: 18,
    carFuelType: 'PETROL',
    bikeCount: 1,
    bikeKmPerDay: 6,
    bikeFuelType: 'PETROL',
    publicTransportWeeklyMode: false,
    busKmPerDay: 4,
    metroKmPerDay: 5,
    flightHoursPerYear: 4,
    tShirtsPerYear: 8,
    jeansPerYear: 3,
    jacketsShoesPerYear: 2,
    dietType: 'EXCLUDED'
  };

  let state = {
    input: { ...DEFAULT_INPUT },
    appliedHabits: new Set(),
    selectedCategory: null,
    activeMobileTab: 'dashboard',
    activeDesktopTab: 'calculator',
    activeFilter: 'all',
    theme: localStorage.getItem('ecometer-theme') || 'dark',
    undoSnapshot: null
  };

  // --- Helpers ---
  const fmtInt = (n) => Math.round(n).toLocaleString('en-US');
  const fmt1 = (n) => Number(n).toFixed(1);
  const fmt2 = (n) => Number(n).toFixed(2);
  const fmt3 = (n) => Number(n).toFixed(3);
  const $ = (id) => document.getElementById(id);

  function calculate(input, appliedHabits) {
    const grid = input.gridEmissionFactor;

    // A. Home Electricity
    const baseAcKg = input.acCount * input.acHoursPerDay * AC_TYPES[input.acType].kwhPerHour * grid * DAYS_PER_YEAR;
    const baseFansKg = input.fanCount * input.fanHoursPerDay * (FAN_TYPES[input.fanType].watts / 1000) * grid * DAYS_PER_YEAR;
    const baseBulbsKg = input.bulbCount * input.bulbHoursPerDay * (BULB_TYPES[input.bulbType].watts / 1000) * grid * DAYS_PER_YEAR;

    // B. Transportation & Travel
    const carMfgKg = input.carCount * (8000 / 10);
    const carOperatingKg = input.carCount > 0 ? input.carKmPerDay * CAR_FUELS[input.carFuelType].kgPerKm * DAYS_PER_YEAR : 0;
    const bikeMfgKg = input.bikeCount * (750 / 10);
    const bikeOperatingKg = input.bikeCount > 0 ? input.bikeKmPerDay * BIKE_FUELS[input.bikeFuelType].kgPerKm * DAYS_PER_YEAR : 0;
    const baseVehiclesKg = carMfgKg + carOperatingKg + bikeMfgKg + bikeOperatingKg;

    const basePublicTransportKg = (input.busKmPerDay * 0.04 + input.metroKmPerDay * 0.02) * DAYS_PER_YEAR;
    const baseFlightsKg = input.flightHoursPerYear * 200;

    // C. Lifestyle & Clothes
    const baseClothesKg = input.tShirtsPerYear * 6 + input.jeansPerYear * 33 + input.jacketsShoesPerYear * 25;
    const baseDietKg = DIET_TYPES[input.dietType].annualKg;

    const baselineAnnualKg = baseAcKg + baseFansKg + baseBulbsKg + baseVehiclesKg + basePublicTransportKg + baseFlightsKg + baseClothesKg + baseDietKg;

    // Conservation Cards (all 6 dynamically scaled)
    const hasAc = input.acCount > 0 && input.acHoursPerDay > 0;
    const coolingConv = hasAc
      ? input.acCount * input.acHoursPerDay * 1.5 * grid * DAYS_PER_YEAR
      : 1 * 8 * 1.5 * grid * DAYS_PER_YEAR;
    const coolingEco = coolingConv * 0.72;
    const coolingActual = hasAc
      ? baseAcKg * (input.acType === 'STANDARD_1_5_TON' ? 0.28 : input.acType === 'INVERTER_5_STAR' ? 0.22 : 0.12)
      : 0;

    const hasFans = input.fanCount > 0 && input.fanHoursPerDay > 0;
    const fansConv = hasFans
      ? input.fanCount * input.fanHoursPerDay * 0.07 * grid * DAYS_PER_YEAR
      : 2 * 10 * 0.07 * grid * DAYS_PER_YEAR;
    const fansEco = fansConv * (28 / 70);
    const fansActual = hasFans && input.fanType === 'STANDARD_70W'
      ? baseFansKg - input.fanCount * input.fanHoursPerDay * 0.028 * grid * DAYS_PER_YEAR
      : 0;

    const hasBulbs = input.bulbCount > 0 && input.bulbHoursPerDay > 0;
    const bulbsConv = hasBulbs
      ? input.bulbCount * Math.max(input.bulbHoursPerDay, 4) * 0.018 * grid * DAYS_PER_YEAR
      : 6 * 6 * 0.018 * grid * DAYS_PER_YEAR;
    const bulbsEco = hasBulbs
      ? input.bulbCount * (Math.max(input.bulbHoursPerDay, 4) * 0.65) * 0.010 * grid * DAYS_PER_YEAR
      : 6 * (6 * 0.65) * 0.010 * grid * DAYS_PER_YEAR;
    const bulbsActual = hasBulbs
      ? Math.max(0, baseBulbsKg - input.bulbCount * (input.bulbHoursPerDay * 0.60) * 0.007 * grid * DAYS_PER_YEAR)
      : 0;

    const hasCarCommute = input.carCount > 0 && input.carKmPerDay > 0;
    const commuteKm = hasCarCommute ? input.carKmPerDay : 20;
    const commuteConv = commuteKm * 0.15 * DAYS_PER_YEAR;
    const commuteEco = commuteKm * 0.03 * DAYS_PER_YEAR;
    const commuteActual = hasCarCommute ? Math.max(0, carOperatingKg - input.carKmPerDay * 0.03 * DAYS_PER_YEAR) : 0;

    const hasFlights = input.flightHoursPerYear > 0;
    const flightHrs = hasFlights ? input.flightHoursPerYear : 4;
    const flightConv = flightHrs * 200;
    const flightEco = flightConv * 0.15;
    const flightActual = hasFlights ? baseFlightsKg * 0.85 : 0;

    const hasClothes = baseClothesKg > 0;
    const wardrobeConv = hasClothes ? baseClothesKg : 18 * 6 + 5 * 33 + 4 * 25;
    const wardrobeEco = wardrobeConv * 0.35;
    const wardrobeActual = hasClothes ? baseClothesKg * 0.65 : 0;

    const makeCard = (id, icon, title, convLabel, ecoLabel, convKg, ecoKg, actualSavings, scaleLabel) => {
      const potential = Math.max(0, convKg - ecoKg);
      const savedPct = convKg > 0 ? Math.round((potential / convKg) * 100) : 0;
      return {
        id, icon, title, convLabel, ecoLabel, convKg, ecoKg,
        potential, savedPct, actualSavings, scaleLabel,
        isApplied: appliedHabits.has(id)
      };
    };

    const conservationCards = [
      makeCard(
        'COOLING_SMART', '❄️', 'Smart Cooling',
        'AC at 18°C all night', 'AC at 25°C + ceiling fan',
        coolingConv, coolingEco, coolingActual,
        hasAc ? `Scaled to your ${input.acCount} AC × ${fmt1(input.acHoursPerDay)}h/day` : 'Example: 1 AC × 8h/day'
      ),
      makeCard(
        'BLDC_FANS', '🌀', 'Efficient Fans',
        'Standard 70W ceiling fans', '28W BLDC energy-saver fans',
        fansConv, fansEco, fansActual,
        hasFans
          ? (input.fanType === 'BLDC_28W' ? 'Already using BLDC fans!' : `Scaled to your ${input.fanCount} fans × ${fmt1(input.fanHoursPerDay)}h/day`)
          : 'Example: 2 fans × 10h/day'
      ),
      makeCard(
        'LED_DAYLIGHT', '💡', 'Smart Lighting',
        'Older 18W CFLs / lights left on', '10W LEDs + daylight harvesting',
        bulbsConv, bulbsEco, bulbsActual,
        hasBulbs ? `Scaled to your ${input.bulbCount} bulbs × ${fmt1(input.bulbHoursPerDay)}h/day` : 'Example: 6 bulbs × 6h/day'
      ),
      makeCard(
        'TRANSIT_COMMUTE', '🚇', 'Daily Commute',
        'Solo petrol car commute', 'Metro / Public bus commute',
        commuteConv, commuteEco, commuteActual,
        hasCarCommute ? `Scaled to your ${Math.round(input.carKmPerDay)} km/day drive` : 'Example: 20 km/day commute'
      ),
      makeCard(
        'RAIL_TRAVEL', '🚆', 'Short-Haul Travel',
        'Domestic flight travel', 'Electric intercity train',
        flightConv, flightEco, flightActual,
        hasFlights ? `Scaled to your ${fmt1(input.flightHoursPerYear)} flight hrs/yr` : 'Example: 4 flight hrs/yr'
      ),
      makeCard(
        'MINDFUL_WARDROBE', '👕', 'Mindful Wardrobe',
        'Fast fashion (frequent buys)', 'Long-wear mindful wardrobe',
        wardrobeConv, wardrobeEco, wardrobeActual,
        hasClothes ? `Scaled to your ${input.tShirtsPerYear + input.jeansPerYear + input.jacketsShoesPerYear} items/yr` : 'Example: 27 fast-fashion items/yr'
      )
    ];

    const effAcKg = Math.max(0, baseAcKg - (appliedHabits.has('COOLING_SMART') ? coolingActual : 0));
    const effFansKg = Math.max(0, baseFansKg - (appliedHabits.has('BLDC_FANS') ? fansActual : 0));
    const effBulbsKg = Math.max(0, baseBulbsKg - (appliedHabits.has('LED_DAYLIGHT') ? bulbsActual : 0));
    const effVehiclesKg = Math.max(0, baseVehiclesKg - (appliedHabits.has('TRANSIT_COMMUTE') ? commuteActual : 0));
    const effFlightsKg = Math.max(0, baseFlightsKg - (appliedHabits.has('RAIL_TRAVEL') ? flightActual : 0));
    const effClothesKg = Math.max(0, baseClothesKg - (appliedHabits.has('MINDFUL_WARDROBE') ? wardrobeActual : 0));

    const effectiveAnnualKg = effAcKg + effFansKg + effBulbsKg + effVehiclesKg + basePublicTransportKg + effFlightsKg + effClothesKg + baseDietKg;
    const effectiveTonnes = effectiveAnnualKg / 1000;
    const effectiveEarths = effectiveTonnes / SUSTAINABLE_TONNES_PER_YEAR;
    const baselineTonnes = baselineAnnualKg / 1000;
    const baselineEarths = baselineTonnes / SUSTAINABLE_TONNES_PER_YEAR;

    const zone = effectiveEarths <= 1.0 ? 'sustainable' : effectiveEarths <= 2.5 ? 'moderate' : 'high';

    const rawBreakdown = [
      { key: 'AC', kg: effAcKg },
      { key: 'FANS', kg: effFansKg },
      { key: 'BULBS', kg: effBulbsKg },
      { key: 'VEHICLES', kg: effVehiclesKg },
      { key: 'PUBLIC_TRANSPORT', kg: basePublicTransportKg },
      { key: 'FLIGHTS', kg: effFlightsKg },
      { key: 'CLOTHES', kg: effClothesKg }
    ];
    if (input.dietType !== 'EXCLUDED') {
      rawBreakdown.push({ key: 'DIET', kg: baseDietKg });
    }

    const breakdown = rawBreakdown
      .map((item) => ({
        ...item,
        share: effectiveAnnualKg > 0 ? item.kg / effectiveAnnualKg : 0
      }))
      .sort((a, b) => b.kg - a.kg);

    return {
      effectiveAnnualKg,
      effectiveDailyKg: effectiveAnnualKg / DAYS_PER_YEAR,
      effectiveHourlyKg: effectiveAnnualKg / HOURS_PER_YEAR,
      effectiveTonnes,
      effectiveEarths,
      zone,
      baselineAnnualKg,
      baselineTonnes,
      baselineEarths,
      totalActiveSavingsKg: Math.max(0, baselineAnnualKg - effectiveAnnualKg),
      totalActiveSavingsEarths: Math.max(0, baselineEarths - effectiveEarths),
      appliedCount: appliedHabits.size,
      electricityKg: effAcKg + effFansKg + effBulbsKg,
      transportKg: effVehiclesKg + basePublicTransportKg + effFlightsKg,
      lifestyleKg: effClothesKg + baseDietKg,
      carMfgKg,
      bikeMfgKg,
      breakdown,
      conservationCards
    };
  }

  function createEarthGlobeSvg(fillFraction, size, uid) {
    const f = Math.max(0, Math.min(1, fillFraction));
    const clipWidth = (44 * f).toFixed(2);
    const showDivider = f > 0.06 && f < 0.94;
    const divX = (2 + 44 * f).toFixed(2);
    return `
      <svg width="${size}" height="${size}" viewBox="0 0 48 48" aria-hidden="true">
        <defs>
          <clipPath id="globe-circle-${uid}">
            <circle cx="24" cy="24" r="21" />
          </clipPath>
          <clipPath id="globe-fill-${uid}">
            <rect x="2" y="2" width="${clipWidth}" height="44" />
          </clipPath>
          <radialGradient id="ocean-${uid}" cx="35%" cy="32%" r="72%">
            <stop offset="0%" stop-color="#2297be" />
            <stop offset="100%" stop-color="#0d4e6a" />
          </radialGradient>
        </defs>
        <circle cx="24" cy="24" r="21" fill="var(--surface-variant)" fill-opacity="0.55" stroke="var(--outline)" stroke-width="1.6" />
        ${f > 0.005 ? `
          <g clip-path="url(#globe-circle-${uid})">
            <g clip-path="url(#globe-fill-${uid})">
              <circle cx="24" cy="24" r="21" fill="url(#ocean-${uid})" />
              <path d="M10 13 C17 9, 22 18, 17 25 C22 30, 18 39, 13 36 C9 29, 7 21, 10 13 Z" fill="#34d399" />
              <path d="M25 11 C36 10, 42 19, 37 27 C34 32, 33 38, 27 35 C25 29, 23 19, 25 11 Z" fill="#34d399" />
              <circle cx="17" cy="16" r="14" fill="white" fill-opacity="0.16" />
            </g>
            ${showDivider ? `<line x1="${divX}" y1="2" x2="${divX}" y2="46" stroke="var(--zone-accent)" stroke-width="1.8" />` : ''}
          </g>
          <circle cx="24" cy="24" r="21" fill="none" stroke="var(--zone-accent)" stroke-width="1.8" stroke-opacity="0.82" />
        ` : ''}
      </svg>
    `;
  }

  function render() {
    const res = calculate(state.input, state.appliedHabits);
    const zoneClass = `zone-${res.zone}`;
    const zoneLabel = res.zone === 'sustainable'
      ? 'Sustainable Zone'
      : res.zone === 'moderate'
        ? 'Moderate Overshoot'
        : 'High Overshoot';

    // Hero Widget
    const hero = $('earths-hero');
    hero.className = `hero-card ${zoneClass}`;
    $('hero-status-badge').textContent = zoneLabel;
    $('hero-earths-num').textContent = fmt1(res.effectiveEarths);
    $('hero-earths-word').textContent = res.effectiveEarths >= 0.95 && res.effectiveEarths <= 1.05 ? 'Earth' : 'Earths';
    $('hero-readout').innerHTML = `If everyone lived like you, humanity would need <strong class="mono">${fmt1(res.effectiveEarths)} Earths</strong> to live comfortably.`;

    const savingsPill = $('hero-savings-pill');
    if (res.totalActiveSavingsKg > 1) {
      savingsPill.classList.remove('hidden');
      savingsPill.textContent = `↓ -${fmt1(res.totalActiveSavingsEarths)} Earths`;
    } else {
      savingsPill.classList.add('hidden');
    }

    // Dynamic Earth Globes Row (up to 8 globes + overflow badge)
    const maxGlobes = 8;
    const totalSlots = Math.max(1, Math.min(maxGlobes, Math.ceil(Math.max(res.effectiveEarths, 0.01))));
    let globesHtml = '';
    for (let i = 0; i < totalSlots; i++) {
      globesHtml += createEarthGlobeSvg(res.effectiveEarths - i, 44, `hero-${i}`);
    }
    if (res.effectiveEarths > maxGlobes + 0.05) {
      globesHtml += `<span class="overflow-globe-pill mono">+${fmt1(res.effectiveEarths - maxGlobes)}</span>`;
    }
    $('hero-globes-row').innerHTML = globesHtml;

    // Compact Sticky Banner (mobile)
    const compactBanner = $('compact-earths-banner');
    compactBanner.className = `compact-banner ${zoneClass}`;
    $('compact-earths-val').textContent = `${fmt1(res.effectiveEarths)} Earths`;
    $('compact-tonnes-val').textContent = `${fmt2(res.effectiveTonnes)} t CO₂e/yr`;
    $('compact-badge').textContent = res.totalActiveSavingsKg > 1
      ? `-${fmtInt(res.totalActiveSavingsKg)} kg/yr`
      : (res.zone === 'sustainable' ? 'Sustainable' : res.zone === 'moderate' ? 'Moderate' : 'Overshoot');

    const miniSlots = Math.max(1, Math.min(4, Math.ceil(Math.max(res.effectiveEarths, 0.01))));
    let miniGlobes = '';
    for (let i = 0; i < miniSlots; i++) {
      miniGlobes += createEarthGlobeSvg(res.effectiveEarths - i, 24, `mini-${i}`);
    }
    $('compact-globes').innerHTML = miniGlobes;

    // KPI Cards
    $('kpi-hourly').textContent = fmt2(res.effectiveHourlyKg);
    $('kpi-daily').textContent = fmt1(res.effectiveDailyKg);
    $('kpi-annual').textContent = fmt2(res.effectiveTonnes);
    $('quick-conserve-sub').textContent = res.appliedCount > 0 ? `${res.appliedCount}/6 swaps active` : '6 eco-swaps ready';

    // Breakdown Donut & Bars
    $('breakdown-total-pill').textContent = `${fmtInt(res.effectiveAnnualKg)} kg/yr`;
    renderBreakdown(res);

    // Input Section Subtotals & Live Labels
    $('grid-subtitle').textContent = `Grid: ${fmt3(state.input.gridEmissionFactor)} kg CO₂/kWh`;
    $('grid-quick-label').textContent = `Grid emission factor: ${fmt3(state.input.gridEmissionFactor)} kg/kWh`;
    $('val-gridFactor').textContent = `${fmt3(state.input.gridEmissionFactor)} kg/kWh`;
    $('range-gridFactor').value = state.input.gridEmissionFactor;

    $('sub-electricity').textContent = `${fmtInt(res.electricityKg)} kg`;
    $('sub-transport').textContent = `${fmtInt(res.transportKg)} kg`;
    $('sub-lifestyle').textContent = `${fmtInt(res.lifestyleKg)} kg`;

    syncInputControls(res);
    renderConservation(res);
  }

  function renderBreakdown(res) {
    const svg = $('donut-svg');
    const r = 82;
    const circ = 2 * Math.PI * r;

    if (res.effectiveAnnualKg <= 0.1) {
      svg.innerHTML = `<circle cx="110" cy="110" r="${r}" fill="none" stroke="var(--surface-variant)" stroke-width="24" />`;
      $('donut-center-label').textContent = 'ZERO';
      $('donut-center-val').textContent = '0.00t';
      $('donut-center-sub').textContent = 'CO₂e / year';
      $('breakdown-bars').innerHTML = `<p class="muted" style="text-align:center;padding:12px 0;">Adjust sliders in the Calculator tab to see your breakdown.</p>`;
      return;
    }

    let offset = 0;
    let svgParts = `<circle cx="110" cy="110" r="${r}" fill="none" stroke="var(--surface-variant)" stroke-width="22" />`;
    const activeItem = res.breakdown.find((b) => b.key === state.selectedCategory) || null;

    res.breakdown.forEach((item) => {
      if (item.share <= 0.002) return;
      const len = item.share * circ;
      const gap = res.breakdown.length > 1 ? Math.min(3.5, len * 0.15) : 0;
      const isSelected = state.selectedCategory === item.key;
      const dimmed = state.selectedCategory && !isSelected;
      const meta = CATEGORY_META[item.key];

      svgParts += `
        <circle
          class="donut-segment"
          data-cat="${item.key}"
          cx="110" cy="110" r="${r}"
          fill="none"
          stroke="var(${meta.colorVar})"
          stroke-width="${isSelected ? 27 : 22}"
          stroke-dasharray="${Math.max(1, len - gap).toFixed(2)} ${circ.toFixed(2)}"
          stroke-dashoffset="${(-offset).toFixed(2)}"
          opacity="${dimmed ? 0.3 : 1}"
        />
      `;
      offset += len;
    });
    svg.innerHTML = svgParts;

    if (activeItem) {
      const meta = CATEGORY_META[activeItem.key];
      $('donut-center-label').textContent = meta.label;
      $('donut-center-label').style.color = `var(${meta.colorVar})`;
      $('donut-center-val').textContent = `${Math.round(activeItem.share * 100)}%`;
      $('donut-center-sub').textContent = `${fmtInt(activeItem.kg)} kg/yr`;
    } else {
      $('donut-center-label').textContent = 'TOTAL';
      $('donut-center-label').style.color = '';
      $('donut-center-val').textContent = `${fmt2(res.effectiveTonnes)}t`;
      $('donut-center-sub').textContent = 'CO₂e / year';
    }

    $('breakdown-bars').innerHTML = res.breakdown.map((item) => {
      const meta = CATEGORY_META[item.key];
      const pct = Math.round(item.share * 100);
      const isSelected = state.selectedCategory === item.key;
      const widthPct = item.kg > 0 ? Math.max(2, item.share * 100) : 0;
      return `
        <button class="bar-row ${isSelected ? 'selected' : ''}" data-cat="${item.key}" style="--row-color: var(${meta.colorVar});" type="button">
          <div class="bar-row-top">
            <span class="bar-row-name"><span class="bar-dot"></span>${meta.label}</span>
            <span class="bar-row-nums mono">
              <span>${fmtInt(item.kg)} kg</span>
              <span class="bar-pct">${pct}%</span>
            </span>
          </div>
          <div class="bar-track"><div class="bar-fill" style="width:${widthPct.toFixed(1)}%"></div></div>
        </button>
      `;
    }).join('');
  }

  function syncInputControls(res) {
    const inp = state.input;

    Object.entries(STEPPER_LIMITS).forEach(([key, cfg]) => {
      const val = inp[key];
      const unit = val === 1 ? cfg.singular : cfg.plural;
      const el = $(`val-${key}`);
      if (el) el.textContent = `${val} ${unit}`;
    });

    $('val-acHours').textContent = `${fmt1(inp.acHoursPerDay)} hrs/day`;
    $('range-acHours').value = inp.acHoursPerDay;

    $('val-fanHours').textContent = `${fmt1(inp.fanHoursPerDay)} hrs/day`;
    $('range-fanHours').value = inp.fanHoursPerDay;

    $('val-bulbHours').textContent = `${fmt1(inp.bulbHoursPerDay)} hrs/day`;
    $('range-bulbHours').value = inp.bulbHoursPerDay;

    $('car-details').classList.toggle('hidden', inp.carCount === 0);
    $('car-mfg-note').textContent = `Includes amortized manufacturing: +${fmtInt(res.carMfgKg)} kg CO₂/yr (8,000 kg / 10 yrs per car)`;
    $('val-carKm').textContent = `${Math.round(inp.carKmPerDay)} km/day`;
    $('range-carKm').value = inp.carKmPerDay;

    $('bike-details').classList.toggle('hidden', inp.bikeCount === 0);
    $('bike-mfg-note').textContent = `Includes amortized manufacturing: +${fmtInt(res.bikeMfgKg)} kg CO₂/yr (750 kg / 10 yrs per bike)`;
    $('val-bikeKm').textContent = `${Math.round(inp.bikeKmPerDay)} km/day`;
    $('range-bikeKm').value = inp.bikeKmPerDay;

    const mult = inp.publicTransportWeeklyMode ? 7 : 1;
    const suffix = inp.publicTransportWeeklyMode ? 'km/wk' : 'km/day';
    $('btn-transit-unit').textContent = inp.publicTransportWeeklyMode ? 'Weekly km' : 'Daily km';
    $('val-busKm').textContent = `${Math.round(inp.busKmPerDay * mult)} ${suffix}`;
    $('range-busKm').value = inp.busKmPerDay;
    $('val-metroKm').textContent = `${Math.round(inp.metroKmPerDay * mult)} ${suffix}`;
    $('range-metroKm').value = inp.metroKmPerDay;

    $('val-flightHours').textContent = `${Math.round(inp.flightHoursPerYear)} hrs/yr`;
    $('range-flightHours').value = inp.flightHoursPerYear;

    const dietNote = $('diet-note');
    if (inp.dietType === 'EXCLUDED') {
      dietNote.classList.add('hidden');
    } else {
      dietNote.classList.remove('hidden');
      dietNote.textContent = `${DIET_TYPES[inp.dietType].label} adds ~${fmtInt(DIET_TYPES[inp.dietType].annualKg)} kg CO₂e/yr to your total.`;
    }

    document.querySelectorAll('[data-key]').forEach((btn) => {
      const k = btn.dataset.key;
      btn.classList.toggle('active', inp[k] === btn.dataset.val);
    });

    // Grid presets active highlight
    document.querySelectorAll('.grid-preset-chip').forEach((chip) => {
      const f = parseFloat(chip.dataset.factor);
      chip.classList.toggle('active', Math.abs(inp.gridEmissionFactor - f) < 0.005);
    });
  }

  function renderConservation(res) {
    $('active-swaps-label').textContent = `ACTIVE SAVINGS (${res.appliedCount}/6)`;
    $('active-savings-kg').textContent = `-${fmtInt(res.totalActiveSavingsKg)} kg CO₂/yr`;

    const shiftEl = $('active-savings-earths');
    if (res.totalActiveSavingsEarths > 0.01) {
      shiftEl.classList.remove('hidden');
      shiftEl.textContent = `Earths: ${fmt1(res.baselineEarths)} → ${fmt1(res.effectiveEarths)}`;
    } else {
      shiftEl.classList.add('hidden');
    }

    const allApplied = res.appliedCount === res.conservationCards.length;
    $('btn-toggle-all-habits').textContent = allApplied ? 'Clear All' : 'Try All 6';

    $('conservation-cards').innerHTML = res.conservationCards.map((c) => `
      <article class="conserve-card ${c.isApplied ? 'applied' : ''}">
        <div class="conserve-card-head">
          <div class="conserve-title-group">
            <span class="conserve-icon">${c.icon}</span>
            <div>
              <h3>${c.title}</h3>
              <span class="muted">${c.scaleLabel}</span>
            </div>
          </div>
          <span class="pct-badge">-${c.savedPct}% CO₂</span>
        </div>

        <div class="compare-grid">
          <div class="compare-box conv">
            <span class="compare-kicker">CONVENTIONAL</span>
            <span class="compare-desc">${c.convLabel}</span>
            <span class="compare-kg mono">${fmtInt(c.convKg)} kg/yr</span>
          </div>
          <div class="compare-box eco">
            <span class="compare-kicker">ECO METHOD</span>
            <span class="compare-desc">${c.ecoLabel}</span>
            <span class="compare-kg mono">${fmtInt(c.ecoKg)} kg/yr</span>
          </div>
        </div>

        <label class="conserve-footer">
          <div>
            <div class="conserve-save-title">🌱 Saves ${fmtInt(c.potential)} kg CO₂/yr</div>
            <div class="muted">
              ${c.isApplied
                ? (c.actualSavings > 0.5 ? `Applied! Cutting ${fmtInt(c.actualSavings)} kg/yr from your score` : 'Already optimized in your current inputs')
                : 'Apply This Habit'}
            </div>
          </div>
          <span class="switch">
            <input type="checkbox" class="habit-toggle" data-habit="${c.id}" ${c.isApplied ? 'checked' : ''} />
            <span class="switch-track"></span>
          </span>
        </label>
      </article>
    `).join('');
  }

  function buildSummaryReport() {
    const res = calculate(state.input, state.appliedHabits);
    const zoneLabel = res.zone === 'sustainable'
      ? 'Sustainable Zone (<= 1.0 Earth)'
      : res.zone === 'moderate'
        ? 'Moderate Overshoot (1.1 - 2.5 Earths)'
        : 'High Overshoot (> 2.5 Earths)';

    const lines = [
      '==========================================',
      '  EcoMeter: Personal Carbon Footprint Report',
      '==========================================',
      '',
      'PLANETARY IMPACT',
      `  Earths Needed : ${fmt1(res.effectiveEarths)} Earths`,
      `  Status        : ${zoneLabel}`,
      `  If everyone lived like you, humanity would need ${fmt1(res.effectiveEarths)} Earths to live comfortably.`,
      '',
      'LIVE EMISSIONS SUMMARY',
      `  Hourly Rate   : ${fmt2(res.effectiveHourlyKg)} kg CO2 / hr`,
      `  Daily Output  : ${fmt1(res.effectiveDailyKg)} kg CO2 / day`,
      `  Annual Total  : ${fmt2(res.effectiveTonnes)} tonnes CO2e / yr (${fmtInt(res.effectiveAnnualKg)} kg)`,
      `  Grid Factor   : ${fmt3(state.input.gridEmissionFactor)} kg CO2 / kWh`,
      '',
      'CATEGORY BREAKDOWN (Annual)'
    ];
    res.breakdown.forEach((b) => {
      const pct = Math.round(b.share * 100);
      const label = CATEGORY_META[b.key].label.padEnd(20, ' ');
      lines.push(`  - ${label} : ${fmtInt(b.kg).padStart(6, ' ')} kg CO2e (${String(pct).padStart(2, ' ')}%)`);
    });
    if (res.appliedCount > 0) {
      lines.push('');
      lines.push(`ACTIVE CONSERVATION SAVINGS (${res.appliedCount} habits applied)`);
      lines.push(`  Carbon Cut    : -${fmtInt(res.totalActiveSavingsKg)} kg CO2e / yr`);
      lines.push(`  Earths Saved  : -${fmt1(res.totalActiveSavingsEarths)} Earths (${fmt1(res.baselineEarths)} -> ${fmt1(res.effectiveEarths)})`);
      res.conservationCards.filter((c) => c.isApplied).forEach((c) => {
        lines.push(`  * ${c.title}: ${c.ecoLabel} (-${fmtInt(c.actualSavings)} kg/yr)`);
      });
    }
    lines.push('');
    lines.push('Generated with EcoMeter • 1.5°C Target: 2.0 t CO2e/person/yr');
    return lines.join('\n');
  }

  // --- Navigation & UI Helpers ---
  function setMobileTab(tab) {
    state.activeMobileTab = tab;
    ['dashboard', 'calculator', 'conserve'].forEach((t) => {
      const pane = $(`pane-${t}`);
      if (pane) pane.classList.toggle('active-tab', t === tab);
    });
    document.querySelectorAll('.nav-item').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.tab === tab);
    });
    $('compact-earths-wrap').classList.toggle('hidden', tab === 'dashboard');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function setDesktopTab(tab) {
    state.activeDesktopTab = tab;
    ['calculator', 'conserve'].forEach((t) => {
      const pane = $(`pane-${t}`);
      if (pane) pane.classList.toggle('active-desktop-pane', t === tab);
    });
    document.querySelectorAll('.desktop-tab').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.desktopTab === tab);
    });
  }

  function applyTheme(theme) {
    state.theme = theme;
    localStorage.setItem('ecometer-theme', theme);
    document.documentElement.setAttribute('data-theme', theme);
    $('theme-color-meta').setAttribute('content', theme === 'dark' ? '#091310' : '#f3f7f5');
    $('theme-icon').textContent = theme === 'dark' ? '☀️' : '🌙';
    $('theme-dark-btn').classList.toggle('active', theme === 'dark');
    $('theme-light-btn').classList.toggle('active', theme === 'light');
  }

  let toastTimer = null;
  function showToast(msg, undoCallback = null) {
    $('toast-msg').textContent = msg;
    const actionBtn = $('toast-action');
    if (undoCallback) {
      actionBtn.classList.remove('hidden');
      actionBtn.onclick = () => {
        undoCallback();
        $('toast').classList.add('hidden');
      };
    } else {
      actionBtn.classList.add('hidden');
    }
    $('toast').classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => $('toast').classList.add('hidden'), 4200);
  }

  function resetToAverage() {
    state.undoSnapshot = {
      input: { ...state.input },
      appliedHabits: new Set(state.appliedHabits)
    };
    const keepGrid = state.input.gridEmissionFactor;
    state.input = { ...DEFAULT_INPUT, gridEmissionFactor: keepGrid };
    state.appliedHabits = new Set();
    state.selectedCategory = null;
    render();
    showToast('Lifestyle reset to average baseline', () => {
      if (!state.undoSnapshot) return;
      state.input = state.undoSnapshot.input;
      state.appliedHabits = state.undoSnapshot.appliedHabits;
      state.undoSnapshot = null;
      render();
    });
  }

  function openShareModal() {
    $('share-preview').textContent = buildSummaryReport();
    $('modal-share').classList.remove('hidden');
  }

  // --- Event Listeners ---
  function initEvents() {
    // Grid Presets
    $('grid-presets').innerHTML = GRID_PRESETS.map((p) => `
      <button class="chip grid-preset-chip" data-factor="${p.factor}" type="button">
        ${p.region} (${fmt3(p.factor)})
      </button>
    `).join('');

    $('grid-presets').addEventListener('click', (e) => {
      const btn = e.target.closest('.grid-preset-chip');
      if (!btn) return;
      state.input.gridEmissionFactor = parseFloat(btn.dataset.factor);
      render();
    });

    $('range-gridFactor').addEventListener('input', (e) => {
      state.input.gridEmissionFactor = parseFloat(e.target.value);
      render();
    });

    // Steppers
    document.querySelectorAll('.step-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        const key = btn.dataset.step;
        const delta = parseInt(btn.dataset.delta, 10);
        const lim = STEPPER_LIMITS[key];
        state.input[key] = Math.max(lim.min, Math.min(lim.max, state.input[key] + delta));
        render();
      });
    });

    // Sliders
    const bindRange = (id, key) => {
      $(id).addEventListener('input', (e) => {
        state.input[key] = parseFloat(e.target.value);
        render();
      });
    };
    bindRange('range-acHours', 'acHoursPerDay');
    bindRange('range-fanHours', 'fanHoursPerDay');
    bindRange('range-bulbHours', 'bulbHoursPerDay');
    bindRange('range-carKm', 'carKmPerDay');
    bindRange('range-bikeKm', 'bikeKmPerDay');
    bindRange('range-busKm', 'busKmPerDay');
    bindRange('range-metroKm', 'metroKmPerDay');
    bindRange('range-flightHours', 'flightHoursPerYear');

    // Option buttons & chips
    document.querySelectorAll('[data-key]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.input[btn.dataset.key] = btn.dataset.val;
        render();
      });
    });

    // Public transport daily/weekly toggle
    $('btn-transit-unit').addEventListener('click', () => {
      state.input.publicTransportWeeklyMode = !state.input.publicTransportWeeklyMode;
      render();
    });

    // Quick flight add buttons
    document.querySelectorAll('[data-add-flight]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const add = parseFloat(btn.dataset.addFlight);
        state.input.flightHoursPerYear = Math.min(80, state.input.flightHoursPerYear + add);
        render();
      });
    });

    // Input Category Filter Chips
    $('input-filter-row').addEventListener('click', (e) => {
      const btn = e.target.closest('[data-filter]');
      if (!btn) return;
      const filter = btn.dataset.filter;
      state.activeFilter = filter;
      document.querySelectorAll('#input-filter-row .chip').forEach((c) => {
        c.classList.toggle('active', c.dataset.filter === filter);
      });
      ['electricity', 'transport', 'lifestyle'].forEach((sec) => {
        const el = $(`sec-${sec}`);
        const show = filter === 'all' || filter === sec;
        el.classList.toggle('hidden', !show);
        if (filter === sec) el.open = true;
      });
    });

    // Breakdown Category Selection
    const onCatClick = (e) => {
      const target = e.target.closest('[data-cat]');
      if (!target) return;
      const cat = target.dataset.cat;
      state.selectedCategory = state.selectedCategory === cat ? null : cat;
      render();
    };
    $('donut-svg').addEventListener('click', onCatClick);
    $('breakdown-bars').addEventListener('click', onCatClick);
    $('donut-center').addEventListener('click', () => {
      state.selectedCategory = null;
      render();
    });

    // Conservation Toggles
    $('conservation-cards').addEventListener('change', (e) => {
      const input = e.target.closest('.habit-toggle');
      if (!input) return;
      const id = input.dataset.habit;
      if (input.checked) state.appliedHabits.add(id);
      else state.appliedHabits.delete(id);
      render();
    });

    $('btn-toggle-all-habits').addEventListener('click', () => {
      if (state.appliedHabits.size === 6) {
        state.appliedHabits.clear();
      } else {
        ['COOLING_SMART', 'BLDC_FANS', 'LED_DAYLIGHT', 'TRANSIT_COMMUTE', 'RAIL_TRAVEL', 'MINDFUL_WARDROBE']
          .forEach((id) => state.appliedHabits.add(id));
      }
      render();
    });

    // Navigation
    document.querySelectorAll('.nav-item').forEach((btn) => {
      btn.addEventListener('click', () => setMobileTab(btn.dataset.tab));
    });
    document.querySelectorAll('[data-jump]').forEach((btn) => {
      btn.addEventListener('click', () => setMobileTab(btn.dataset.jump));
    });
    $('compact-earths-banner').addEventListener('click', () => setMobileTab('dashboard'));

    document.querySelectorAll('.desktop-tab').forEach((btn) => {
      btn.addEventListener('click', () => setDesktopTab(btn.dataset.desktopTab));
    });

    // Topbar & Modals
    $('btn-theme').addEventListener('click', () => applyTheme(state.theme === 'dark' ? 'light' : 'dark'));
    $('theme-dark-btn').addEventListener('click', () => applyTheme('dark'));
    $('theme-light-btn').addEventListener('click', () => applyTheme('light'));

    $('btn-settings').addEventListener('click', () => $('modal-settings').classList.remove('hidden'));
    $('btn-grid-quick').addEventListener('click', () => $('modal-settings').classList.remove('hidden'));

    $('btn-reset-top').addEventListener('click', resetToAverage);
    $('btn-reset-main').addEventListener('click', resetToAverage);

    $('btn-share-top').addEventListener('click', openShareModal);
    $('btn-share-main').addEventListener('click', openShareModal);

    document.querySelectorAll('[data-close-modal]').forEach((btn) => {
      btn.addEventListener('click', () => $(btn.dataset.closeModal).classList.add('hidden'));
    });
    document.querySelectorAll('.modal-backdrop').forEach((backdrop) => {
      backdrop.addEventListener('click', (e) => {
        if (e.target === backdrop) backdrop.classList.add('hidden');
      });
    });

    // Share / Download Actions
    $('btn-download-txt').addEventListener('click', () => {
      const blob = new Blob([buildSummaryReport()], { type: 'text/plain;charset=utf-8' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'ecometer-carbon-summary.txt';
      a.click();
      URL.revokeObjectURL(url);
      $('modal-share').classList.add('hidden');
      showToast('EcoMeter summary downloaded');
    });

    $('btn-copy-report').addEventListener('click', async () => {
      try {
        await navigator.clipboard.writeText(buildSummaryReport());
        showToast('Summary copied to clipboard');
      } catch {
        showToast('Could not access clipboard');
      }
    });

    $('btn-native-share').addEventListener('click', async () => {
      const text = buildSummaryReport();
      if (navigator.share) {
        try {
          await navigator.share({ title: 'My EcoMeter Carbon Footprint Summary', text });
          $('modal-share').classList.add('hidden');
        } catch {
          // User canceled share sheet
        }
      } else {
        try {
          await navigator.clipboard.writeText(text);
          $('modal-share').classList.add('hidden');
          showToast('Summary copied — paste anywhere to share!');
        } catch {
          showToast('Use Save .txt to export your summary');
        }
      }
    });

    // iOS Safari Install Banner Detection
    const isIos = /iphone|ipad|ipod/i.test(navigator.userAgent);
    const isStandalone = window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;
    const dismissed = localStorage.getItem('ecometer-ios-tip-dismissed') === '1';
    if (isIos && !isStandalone && !dismissed) {
      $('ios-install-banner').classList.remove('hidden');
    }
    $('btn-dismiss-ios').addEventListener('click', () => {
      $('ios-install-banner').classList.add('hidden');
      localStorage.setItem('ecometer-ios-tip-dismissed', '1');
    });
  }

  // Register Service Worker for offline PWA support
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    });
  }

  applyTheme(state.theme);
  initEvents();
  render();
})();

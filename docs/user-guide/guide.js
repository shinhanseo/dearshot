'use strict';

const languageButtons = document.querySelectorAll('[data-lang]');
const imageViewer = document.getElementById('image-viewer');
const viewerPreview = document.getElementById('viewer-preview');

function savedLanguage() {
  try { return localStorage.getItem('dearshot-guide-language'); }
  catch { return null; }
}

function make(tag, text, className) {
  const element = document.createElement(tag);
  if (text) element.textContent = text;
  if (className) element.className = className;
  return element;
}

function labeledStep(text) {
  const step = make('li');
  text.split('**').forEach((part, index) => {
    step.append(index % 2 ? make('strong', part) : document.createTextNode(part));
  });
  return step;
}

function buildChapter(section, copy) {
  const chapter = make('section', null, 'chapter');
  chapter.id = section.id;
  chapter.setAttribute('aria-labelledby', `${section.id}-title`);
  const heading = make('h2', section.title);
  heading.id = `${section.id}-title`;
  chapter.append(heading, make('p', section.lead, 'chapter-lead'));

  if (section.image) {
    const figure = make('figure');
    const image = make('img');
    image.src = section.image;
    image.alt = section.caption;
    image.loading = 'lazy';
    image.decoding = 'async';
    const enlarge = make('button', null, 'enlarge');
    enlarge.type = 'button';
    enlarge.setAttribute('aria-label', `${copy.enlarge} · ${section.title}`);
    enlarge.append(image, make('span', copy.enlarge));
    enlarge.addEventListener('click', () => {
      viewerPreview.src = section.image;
      viewerPreview.alt = section.caption;
      imageViewer.showModal();
    });
    figure.append(enlarge, make('figcaption', section.caption));
    chapter.append(figure);
  }

  const topics = make('div', null, 'topics');
  section.topics.forEach(([title, steps]) => {
    const topic = make('article', null, 'topic');
    const list = make('ol');
    list.append(...steps.map(labeledStep));
    topic.append(make('h3', title), list);
    topics.append(topic);
  });
  chapter.append(topics);
  return chapter;
}

function render(lang) {
  const copy = guide[lang];
  document.documentElement.lang = lang;
  document.title = copy.title;
  languageButtons.forEach((button) => {
    button.setAttribute('aria-pressed', String(button.dataset.lang === lang));
  });
  const labels = {
    'header-label': copy.label,
    'hero-title': copy.hero,
    'hero-intro': copy.intro,
    'start-link': copy.start,
    'browse-link': copy.all,
    'contents-title': copy.onPage,
    'privacy-link': copy.privacy,
    'quick-title': copy.quickTitle,
    'viewer-title': copy.viewerTitle,
    'viewer-close': copy.close,
  };
  Object.entries(labels).forEach(([id, text]) => {
    document.getElementById(id).textContent = text;
  });
  document.querySelector('.skip').textContent = copy.skip;
  document.getElementById('hero-image').alt = copy.heroAlt;
  document.getElementById('privacy-link').href = copy.privacyUrl;
  document.getElementById('quick-list').replaceChildren(...copy.quickLinks.map(([id, label]) => {
    const item = make('li');
    const link = make('a', label);
    link.href = `#${id}`;
    item.append(link);
    return item;
  }));
  document.getElementById('contents-list').replaceChildren(...copy.sections.map((section) => {
    const item = make('li');
    const link = make('a', section.category);
    link.href = `#${section.id}`;
    item.append(link);
    return item;
  }));
  document.getElementById('chapters').replaceChildren(...copy.sections.map((section) => buildChapter(section, copy)));
}

languageButtons.forEach((button) => {
  button.addEventListener('click', () => {
    const lang = button.dataset.lang;
    try { localStorage.setItem('dearshot-guide-language', lang); } catch {}
    const url = new URL(location.href);
    url.searchParams.set('lang', lang);
    history.replaceState(null, '', url);
    render(lang);
  });
});

const requestedLanguage = new URLSearchParams(location.search).get('lang');
const preferred = savedLanguage();
const initialLanguage = [requestedLanguage, preferred].find((lang) => Object.hasOwn(guide, lang));
render(initialLanguage ?? (navigator.language.toLowerCase().startsWith('ko') ? 'ko' : 'en'));
if (location.hash) {
  document.getElementById(location.hash.slice(1))?.scrollIntoView();
}

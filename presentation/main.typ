// Theme: touying-htwk-stripes (MIT License, (c) 2026 KlnSdr)
// https://github.com/KlnSdr/touying-htwk-stripes
// Unofficial theme, not affiliated with HTWK Leipzig.
#import "@preview/touying-htwk-stripes:1.0.1": *

// ---- Metadata: keep in sync with "paper/11 - Softwarearchitektur -.tex" ---------------------------
#let title = [Titel des Belegs]
#let authors = ("Philipp Breske", "Julian Uhlich", "Finn Wulfert")
#let modul = [Modul "Software Engineering" (Prof. Dr. Andreas Both, Wintersemester 2026/2027) an der HTWK Leipzig]
#let lizenz = [Lizenz: #link("https://creativecommons.org/licenses/by/4.0/")[CC BY 4.0]]
// Date of the presentation (shown on the title slide and in every footer)
#let datum = datetime(year: 2027, month: 1, day: 15)

#set text(lang: "de")

#show: htwk-stripes-theme.with(
  aspect-ratio: "4-3",
  title: title,
  subtitle: [Beleg 11],
  authors: authors,
  authors-title-slide: authors.join(linebreak()),
  date: datum,
  // Right column of the title slide: module line and license (required on page 1)
  institution: text(size: 0.55em)[#modul \ #v(0.3em) #lizenz],
  // HTWK logos are not part of the theme (and not covered by its license).
  // Only add them if you are allowed to use them, e.g.:
  // logo-institution: image("assets/htwk.svg"),
  logo-institution: none,
  logo-faculty: none,
)

#htwk-title-slide()

#htwk-outline()

#include "sections/01-einleitung.typ"
#include "sections/02-hauptteil.typ"
#include "sections/03-zusammenfassung.typ"

// Bibliography slide: uncomment once you cite something with @key.
// The paper's .bib file can be reused, e.g. "../paper/references.bib"
// (compile with --root .. so Typst may read files outside this folder).
// #htwk-sources(bibliography(title: none, "../paper/references.bib"))

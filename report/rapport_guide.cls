\NeedsTeXFormat{LaTeX2e}
\ProvidesClass{rapport_guide}[2026/12/09 Shared Allsafe report style]
\LoadClass[12pt,a4paper,oneside]{report}

% Style adapted from the supplied rapport_guide.cls.
% This shared class contains formatting only; report content stays in main.tex.
\RequirePackage{iftex}
\RequirePackage[french]{babel}
\ifPDFTeX
  \RequirePackage[utf8]{inputenc}
  \RequirePackage[T1]{fontenc}
  \RequirePackage{newtxtext,newtxmath}
\else
  \RequirePackage{fontspec}
  \setmainfont{Times New Roman}
\fi

\RequirePackage[table]{xcolor}
\RequirePackage[a4paper,top=2.5cm,bottom=2.5cm,left=2.5cm,right=2.5cm,headheight=19pt]{geometry}
\RequirePackage{setspace}
\RequirePackage{ragged2e}
\RequirePackage{titlesec}
\RequirePackage{fancyhdr}
\RequirePackage{caption}
\RequirePackage{graphicx}
\RequirePackage{float}
\RequirePackage{subcaption}
\RequirePackage{array}
\RequirePackage{longtable}
\RequirePackage{tocloft}
\RequirePackage{etoolbox}
\RequirePackage{chngcntr}
\RequirePackage{enumitem}
\RequirePackage{booktabs}
\RequirePackage{tabularx}
\RequirePackage{multirow}
\RequirePackage{hyperref}
\RequirePackage{xurl}

\definecolor{headerblue}{RGB}{31,73,125}
\definecolor{rowblue}{RGB}{223,231,241}
\definecolor{abbrgray}{gray}{0.38}

\hypersetup{
  breaklinks=true,
  colorlinks=true,
  linkcolor=black,
  filecolor=black,
  citecolor=black,
  urlcolor=blue
}
\urlstyle{same}

\setcounter{secnumdepth}{4}
\setcounter{tocdepth}{4}
\onehalfspacing
\setlength{\parindent}{1cm}
\AtBeginDocument{\justifying}

% Headings follow the supplied class: uppercase chapter titles and numbered
% sections, with Times-like text and generous academic spacing.
\renewcommand{\thechapter}{\Roman{chapter}}
\titleformat{\chapter}[display]
  {\normalfont\bfseries\fontsize{16}{19.2}\selectfont\raggedleft}
  {\MakeUppercase{\chaptername\ \arabic{chapter}}}{0pt}{\MakeUppercase}
\titlespacing*{\chapter}{0pt}{0pt}{54pt}

\titleformat{name=\chapter,numberless}[display]
  {\normalfont\bfseries\fontsize{16}{19.2}\selectfont\raggedleft}
  {}{0pt}{\MakeUppercase}
\titlespacing*{name=\chapter,numberless}{0pt}{0pt}{54pt}

\renewcommand\thesection{\Roman{section}}
\titleformat{\section}
  {\normalfont\bfseries\fontsize{14}{16.8}\selectfont}
  {\thesection.}{0.5em}{}
\titlespacing*{\section}{0pt}{12pt}{12pt}

\renewcommand\thesubsection{\thesection.\arabic{subsection}}
\titleformat{\subsection}
  {\normalfont\bfseries\fontsize{12}{14.4}\selectfont}
  {\thesubsection}{0.5em}{}
\titlespacing*{\subsection}{0pt}{6pt}{6pt}

\renewcommand\thesubsubsection{\thesubsection.\arabic{subsubsection}}
\titleformat{\subsubsection}
  {\normalfont\bfseries\fontsize{12}{14.4}\selectfont}
  {\thesubsubsection}{0.5em}{}
\titlespacing*{\subsubsection}{0pt}{6pt}{6pt}

\renewcommand{\thefigure}{\Roman{chapter}.\arabic{figure}}
\counterwithin{figure}{chapter}
\captionsetup[figure]{font={small,it},labelfont={small,it},justification=centering,skip=6pt,position=bottom}
\renewcommand{\thetable}{\arabic{chapter}.\arabic{table}}
\counterwithin{table}{chapter}
\captionsetup[table]{labelfont=bf,textfont=it,font=footnotesize,justification=centering,skip=6pt,position=top}

\renewcommand{\chaptermark}[1]{\markboth{\textit{Chapitre \arabic{chapter} : #1}}{}}
\fancyhf{}
\fancyhead[L]{\small\itshape\nouppercase{\leftmark}}
\fancyfoot[R]{\thepage}
\renewcommand{\headrulewidth}{0.6pt}
\renewcommand{\footrulewidth}{0pt}
\fancypagestyle{plain}{
  \fancyhf{}
  \fancyhead[L]{\small\itshape\nouppercase{\leftmark}}
  \fancyfoot[R]{\thepage}
  \renewcommand{\headrulewidth}{0.6pt}
  \renewcommand{\footrulewidth}{0pt}
}

\providecommand{\specialsection}[1]{%
  \clearpage
  \markboth{#1}{}%
  \thispagestyle{fancy}%
  \vspace*{0pt}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{#1}\par}%
  \vspace*{54pt}%
  \addcontentsline{toc}{chapter}{#1}%
}
\providecommand{\dedicace}[1]{%
  \clearpage\thispagestyle{empty}\vspace*{0pt}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{#1}\par}%
  \vspace*{54pt}%
}
\providecommand{\remerciements}[1]{%
  \clearpage\thispagestyle{empty}\vspace*{0pt}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{#1}\par}%
  \vspace*{54pt}%
}

\providecommand{\tabledematieres}{%
  \clearpage\markboth{Table des matières}{}\vspace*{0pt}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{TABLE DES MATIÈRES}\par}%
  \begingroup\renewcommand{\contentsname}{}\tableofcontents\endgroup
  \clearpage
}
\providecommand{\listedesabreviations}{\specialsection{Liste des abréviations}}
\providecommand{\listedesfigures}{%
  \clearpage\markboth{Liste des figures}{}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{LISTE DES FIGURES}\par}%
  \begingroup\renewcommand{\listfigurename}{}\listoffigures\endgroup\clearpage
}
\providecommand{\listedestableaux}{%
  \clearpage\markboth{Liste des tableaux}{}%
  {\raggedleft\normalfont\bfseries\fontsize{16}{19.2}\selectfont\MakeUppercase{LISTE DES TABLEAUX}\par}%
  \begingroup\renewcommand{\listtablename}{}\listoftables\endgroup\clearpage
}

\newenvironment{abbrlist}{%
  \begin{list}{}{%
    \setlength{\labelwidth}{2.7cm}%
    \setlength{\labelsep}{0.5cm}%
    \setlength{\leftmargin}{3.2cm}%
    \setlength{\itemsep}{0.5em}%
    \setlength{\parsep}{0pt}%
    \setlength{\topsep}{0pt}%
    \setlength{\parindent}{0pt}%
    \raggedright
    \renewcommand{\makelabel}[1]{\textbf{##1}\hfil}}%
}{\end{list}}
\newcommand{\abbrentry}[2]{\item[#1]{\color{abbrgray}#2}}

\providecommand{\frontmatter}{\clearpage\pagenumbering{gobble}}
\providecommand{\mainmatter}{\clearpage\pagenumbering{arabic}\setcounter{page}{1}\pagestyle{fancy}}
\renewcommand{\bibname}{RÉFÉRENCES BIBLIOGRAPHIQUES}
\endinput
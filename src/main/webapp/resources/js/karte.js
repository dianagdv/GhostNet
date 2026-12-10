(function () {
  "use strict";

  var el = document.getElementById("weltkarte");
  if (!el) {
    return;
  }

  if (typeof L === "undefined") {
    el.textContent =
      "Die Karte konnte nicht geladen werden. Für die Kartendarstellung wird eine " +
      "Internetverbindung benötigt (Leaflet und OpenStreetMap).";
    el.className = "karte-fehler";
    return;
  }

  var netze = [];
  try {
    netze = JSON.parse(el.getAttribute("data-netze") || "[]");
  } catch (e) {
    console.error("GhostNet: Kartendaten konnten nicht gelesen werden", e);
  }

  el.textContent = "";

  var karte = L.map(el, { worldCopyJump: true, minZoom: 2 }).setView(
    [20, 0],
    2,
  );
  L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 18,
    attribution:
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>-Mitwirkende',
  }).addTo(karte);

  var FARBEN = { frei: "#e8890c", meins: "#2e8540", andere: "#1d70b8" };

  function kategorie(n) {
    if (n.meins) {
      return "meins";
    }
    if (n.uebernehmbar) {
      return "frei";
    }
    return "andere";
  }

  function ausfuehren(aktion, id) {
    var feld = document.getElementById("kartenAktion:netzId");
    var knopf = document.getElementById("kartenAktion:" + aktion);
    if (!feld || !knopf) {
      return;
    }
    feld.value = id;
    knopf.click();
  }

  function knopf(text, klasse, aktion, id, frage) {
    var b = document.createElement("button");
    b.type = "button";
    b.className = "button klein-btn " + klasse;
    b.textContent = text;
    b.addEventListener("click", function () {
      if (frage && !window.confirm(frage)) {
        return;
      }
      b.disabled = true;
      ausfuehren(aktion, id);
    });
    return b;
  }

  function zeile(box, beschriftung, wert) {
    if (wert === null || wert === undefined || wert === "") {
      return;
    }
    var d = document.createElement("div");
    var s = document.createElement("strong");
    s.textContent = beschriftung + ": ";
    d.appendChild(s);
    d.appendChild(document.createTextNode(wert));
    box.appendChild(d);
  }

  function mitTelefon(name, telefon) {
    return telefon ? name + " (" + telefon + ")" : name;
  }

  function popupInhalt(n) {
    var box = document.createElement("div");
    box.className = "popup";

    var titel = document.createElement("h3");
    titel.textContent = "Netz Nr. " + n.id;
    box.appendChild(titel);

    zeile(box, "Status", n.statusText);
    zeile(box, "Standort", n.lat.toFixed(5) + ", " + n.lon.toFixed(5));
    zeile(box, "Größe", n.groesse.toLocaleString("de-DE") + " m²");
    zeile(
      box,
      "Gemeldet",
      (n.gemeldetAm || "") +
        (n.melder
          ? " von " + mitTelefon(n.melder, n.melderTelefon)
          : " (anonym)"),
    );

    var bergende = "noch frei";
    if (n.meins) {
      bergende = n.bergende + " (du)";
    } else if (n.bergende) {
      bergende = mitTelefon(n.bergende, n.bergendeTelefon);
    }
    zeile(box, "Bergende Person", bergende);

    var aktionen = document.createElement("div");
    aktionen.className = "popup-aktionen";
    if (n.uebernehmbar) {
      aktionen.appendChild(
        knopf("Bergung übernehmen", "primaer", "uebernehmen", n.id),
      );
    }
    if (n.geborgenMeldbar) {
      aktionen.appendChild(
        knopf(
          "Als geborgen melden",
          "erfolg",
          "geborgen",
          n.id,
          "Netz Nr. " + n.id + " wirklich als geborgen melden?",
        ),
      );
    }
    if (aktionen.children.length > 0) {
      box.appendChild(aktionen);
    }
    return box;
  }

  var punkte = [];
  netze.forEach(function (n) {
    if (typeof n.lat !== "number" || typeof n.lon !== "number") {
      return;
    }
    var marker = L.circleMarker([n.lat, n.lon], {
      radius: 9,
      color: "#ffffff",
      weight: 2,
      fillColor: FARBEN[kategorie(n)],
      fillOpacity: 0.9,
    }).addTo(karte);
    marker.bindPopup(popupInhalt(n));
    marker.bindTooltip("Netz Nr. " + n.id + " – " + n.statusText);
    punkte.push([n.lat, n.lon]);
  });

  if (punkte.length === 1) {
    karte.setView(punkte[0], 6);
  } else if (punkte.length > 1) {
    karte.fitBounds(punkte, { padding: [40, 40], maxZoom: 8 });
  }
})();

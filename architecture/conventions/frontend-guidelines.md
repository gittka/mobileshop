# Conventions Frontend

## 🏗 Architecture & Structure

- **Angular Version:** 19.2+ (Standalone Components).
- **Style:** Tailwind CSS 4.0 + Angular Material.
- **State:** Utilisation préférentielle des **Signals** pour l'état réactif des composants.

## 📂 Organisation des fichiers

```text
src/app/
  feature/          # Une fonctionnalité (ex: catalog, auth)
    ui/             # Composants UI spécifiques à la feature
    feature.component.ts
    feature.routes.ts
  shared/           # Code partagé
    services/       # Services (Data fetching, logic)
    ui/             # Composants UI génériques (Atom/Molecule)
    pipes/          # Pipes personnalisés
    directives/     # Directives personnalisées
    types.ts        # Interfaces et Types TS
```

## 📜 Règles de Codage

### Naming
- **Fichiers:** `kebab-case.component.ts`, `kebab-case.service.ts`.
- **Classes:** `PascalCase`.
- **Variables/Méthodes:** `camelCase`.

### Composants
- Utiliser `standalone: true`.
- Injection via la fonction `inject()` plutôt que le constructeur.
- Préférer le template inline pour les petits composants (< 50 lignes), sinon fichier `.html`.

### Services & API
- Préfixe `API_BASE` pour toutes les URLs (via `http.util.ts`).
- Toujours typer les retours d'API avec `ApiResponse<T>`.
- Gérer les erreurs via l'intercepteur global et le `SnackbarService`.

## 🎨 Styles
- Utiliser au maximum les classes utilitaires Tailwind.
- Éviter le CSS personnalisé dans les composants (`styles: []`) sauf pour des cas très spécifiques (ex: animations complexes, sélecteurs tiers).
- Les classes globales sont dans `styles.css`.

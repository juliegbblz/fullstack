// Cours 3 « Éprouver » : faire monter progressivement la charge sur GET /films.
// Lancement : k6 run charge-k6.js
// Pour viser une autre route : k6 run -e URL="http://localhost:8080/films/1" charge-k6.js
import http from 'k6/http';
import { check, sleep } from 'k6';

const URL = __ENV.URL || 'http://localhost:8080/films?page=0&size=10';

export const options = {
  // 10, puis 50, puis 100 utilisateurs simultanés, puis on redescend.
  stages: [
    { duration: '20s', target: 10 },
    { duration: '20s', target: 50 },
    { duration: '20s', target: 100 },
    { duration: '10s', target: 0 },
  ],
};

export default function () {
  // Accept-Encoding gzip : comme un vrai navigateur, pour profiter de la compression.
  const r = http.get(URL, { headers: { 'Accept-Encoding': 'gzip' } });
  check(r, { 'statut 200': (x) => x.status === 200 });
  sleep(1); // un utilisateur réel ne clique pas en continu
}

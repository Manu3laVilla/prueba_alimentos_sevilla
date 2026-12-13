import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const backendDir = path.join(repoRoot, 'backend');
const esWindows = process.platform === 'win32';
const comando = esWindows ? 'mvnw.cmd' : './mvnw';
const argumentos = process.argv.slice(2);

/** @param {string} javaHome */
function versionJava(javaHome) {
	const release = path.join(javaHome, 'release');
	if (!fs.existsSync(release)) {
		return 0;
	}
	const texto = fs.readFileSync(release, 'utf8');
	const coincidencia = texto.match(/JAVA_VERSION="(\d+)/);
	return coincidencia ? Number(coincidencia[1]) : 0;
}

function jdk21EnWindows() {
	const base = 'C:\\Program Files\\Java';
	if (!fs.existsSync(base)) {
		return null;
	}
	const candidatos = fs
		.readdirSync(base, { withFileTypes: true })
		.filter((d) => d.isDirectory() && /^jdk-21/i.test(d.name))
		.map((d) => path.join(base, d.name))
		.sort((a, b) => versionJava(b) - versionJava(a));
	return candidatos[0] ?? null;
}

function entornoConJava21() {
	const entorno = { ...process.env };
	const minima = 21;
	const actual = entorno.JAVA_HOME ? versionJava(entorno.JAVA_HOME) : 0;
	if (actual >= minima) {
		return entorno;
	}
	if (esWindows) {
		const jdk21 = jdk21EnWindows();
		if (jdk21) {
			entorno.JAVA_HOME = jdk21;
			const bin = path.join(jdk21, 'bin');
			const pathActual = entorno.Path ?? entorno.PATH ?? '';
			if (!pathActual.toLowerCase().includes(bin.toLowerCase())) {
				entorno.Path = `${bin};${pathActual}`;
				entorno.PATH = entorno.Path;
			}
		}
	}
	return entorno;
}

const resultado = spawnSync(comando, argumentos, {
	cwd: backendDir,
	stdio: 'inherit',
	shell: esWindows,
	env: entornoConJava21(),
});

if (resultado.error) {
	console.error(resultado.error.message);
	process.exit(1);
}

process.exit(resultado.status ?? 1);
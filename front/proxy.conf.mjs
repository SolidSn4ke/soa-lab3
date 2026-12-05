import { readFileSync } from 'node:fs';
import { Agent } from 'node:https';

export default {
    '/ribbon/labwork-service': {
        target: 'https://127.0.0.1:42700',
        agent: new Agent({
            ca: readFileSync(new URL('./deploy/helios/certs/gateway.crt', import.meta.url)),
        }),
    },
};

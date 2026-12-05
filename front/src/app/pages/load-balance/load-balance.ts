import { HttpClient } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { API_URLS } from '../../constants/api.constants';

interface ServerStats {
    host: string;
    totalRequests: number;
    isAlive: boolean;
}

@Component({
    selector: 'app-load-balance',
    templateUrl: './load-balance.html',
    styleUrl: './load-balance.scss',
})
export class LoadBalance implements OnInit {
    private readonly http = inject(HttpClient);
    private readonly destroyRef = inject(DestroyRef);

    protected readonly servers = signal<ServerStats[]>([]);
    protected readonly isLoading = signal(false);
    protected readonly hasError = signal(false);

    ngOnInit(): void {
        this.refresh();
    }

    protected refresh(): void {
        this.isLoading.set(true);
        this.hasError.set(false);

        this.http.get<ServerStats[]>(API_URLS.loadBalance, {
            headers: { Accept: 'application/json' },
        }).pipe(
            takeUntilDestroyed(this.destroyRef),
            finalize(() => this.isLoading.set(false)),
        ).subscribe({
            next: servers => this.servers.set(servers),
            error: () => this.hasError.set(true),
        });
    }
}

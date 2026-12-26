import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import {
  ApiService,
  Artist,
  Category,
  Song,
  Playlist,
  Country,
  CreateArtistRequest,
  CreateCategoryRequest,
  CreateSongRequest,
  CreatePlaylistRequest
} from '../../api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  // Data arrays
  protected songs: Song[] = [];
  protected artists: Artist[] = [];
  protected categories: Category[] = [];
  protected playlists: Playlist[] = [];
  protected countries: Country[] = [];

  // State variables
  protected loadingSongs = false;
  protected statusMessage = 'Loading data...';
  protected errorMessage = '';
  protected isAdmin = false; // Role-based flag

  // Form Groups
  protected readonly artistForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    country: [''],
    biography: [''],
    birthDate: ['']
  });

  protected readonly categoryForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['']
  });

  protected readonly songForm = this.fb.nonNullable.group({
    name: ['', Validators.required],
    duration: [0, [Validators.required, Validators.min(1)]],
    releaseDate: [''],
    active: [true],
    artistId: [0, [Validators.required, Validators.min(1)]],
    categoryId: [0, [Validators.required, Validators.min(1)]]
  });

  protected readonly playlistForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['']
  });

  protected readonly addToPlaylistForm = this.fb.nonNullable.group({
    playlistId: [0, [Validators.required, Validators.min(1)]],
    songId: [0, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    if (!localStorage.getItem('spoti-token')) {
      this.router.navigate(['/auth']);
      return;
    }

    // Check if the logged-in user is an ADMIN
    const currentRole = localStorage.getItem('spoti-role');
    this.isAdmin = currentRole === 'ADMIN';

    this.refreshData();
    this.statusMessage = this.isAdmin
      ? 'Admin session active. All management tools are unlocked.'
      : 'User session active. You can manage your playlists.';
  }

  protected logout(): void {
    localStorage.removeItem('spoti-token');
    localStorage.removeItem('spoti-role'); // Clear role on logout
    this.router.navigate(['/auth']);
  }

  // --- CREATION METHODS ---

  protected createArtist(): void {
    if (this.artistForm.invalid) return;
    const payload: CreateArtistRequest = this.artistForm.getRawValue();
    this.api.createArtist(payload).subscribe({
      next: () => {
        this.statusMessage = 'Artist created successfully.';
        this.artistForm.reset({ name: '', country: '', biography: '', birthDate: '' });
        if (this.isAdmin) this.refreshArtists();
      },
      error: (err) => this.handleError(err)
    });
  }

  protected createCategory(): void {
    if (this.categoryForm.invalid) return;
    const payload: CreateCategoryRequest = this.categoryForm.getRawValue();
    this.api.createCategory(payload).subscribe({
      next: () => {
        this.statusMessage = 'Category created successfully.';
        this.categoryForm.reset({ name: '', description: '' });
        if (this.isAdmin) this.refreshCategories();
      },
      error: (err) => this.handleError(err)
    });
  }

  protected createSong(): void {
    if (this.songForm.invalid) return;
    const formValue = this.songForm.getRawValue();
    const payload: CreateSongRequest = {
      ...formValue,
      duration: Number(formValue.duration),
      artistId: Number(formValue.artistId),
      categoryId: Number(formValue.categoryId)
    };

    this.api.createSong(payload).subscribe({
      next: () => {
        this.statusMessage = 'Song created and list updated.';
        this.songForm.reset({ name: '', duration: 0, releaseDate: '', active: true, artistId: 0, categoryId: 0 });
        this.refreshSongs();
      },
      error: (err) => this.handleError(err)
    });
  }

  protected createPlaylist(): void {
    if (this.playlistForm.invalid) return;
    const payload: CreatePlaylistRequest = this.playlistForm.getRawValue();
    this.api.createPlaylist(payload).subscribe({
      next: () => {
        this.statusMessage = 'Playlist created successfully.';
        this.playlistForm.reset({ name: '', description: '' });
        this.refreshPlaylists();
      },
      error: (err) => this.handleError(err)
    });
  }

  protected addSongToPlaylist(): void {
    if (this.addToPlaylistForm.invalid) return;
    const formValue = this.addToPlaylistForm.getRawValue();

    this.api.addSongToPlaylist(Number(formValue.playlistId), Number(formValue.songId)).subscribe({
      next: () => {
        this.statusMessage = 'Song successfully added to the playlist.';
        this.addToPlaylistForm.reset({ playlistId: 0, songId: 0 });
        this.refreshPlaylists();
      },
      error: (err) => this.handleError(err)
    });
  }

  // --- DATA FETCHING METHODS ---

  protected refreshAll(): void {
    this.refreshData();
  }

  protected trackBySongId(_: number, song: Song): number {
    return song.id;
  }

  private refreshData(): void {
    this.refreshSongs(); // Everyone needs songs to add to their playlists
    if (this.isAdmin) {
      this.refreshArtists();
      this.refreshCategories();
      this.refreshCountries()
    }
    this.refreshPlaylists();
  }

  protected deleteSong(id: number): void {
    if (confirm('Are you sure you want to delete this song?')) {
      this.api.deleteSong(id).subscribe({
        next: () => {
          this.statusMessage = 'Song successfully deleted.';
          this.refreshSongs();
        },
        error: (err) => this.handleError(err)
      });
    }
  }

  private refreshSongs(): void {
    this.loadingSongs = true;
    this.api.getSongs().pipe(finalize(() => (this.loadingSongs = false))).subscribe({
      next: (songs) => this.songs = songs,
      error: (err) => this.handleError(err)
    });
  }

  private refreshArtists(): void {
    this.api.getArtists().subscribe({
      next: (artists) => this.artists = artists,
      error: (err) => this.handleError(err)
    });
  }

  private refreshCategories(): void {
    this.api.getCategories().subscribe({
      next: (categories) => this.categories = categories,
      error: (err) => this.handleError(err)
    });
  }

  protected deletePlaylist(id: number): void {
    if (confirm('Are you sure you want to delete this playlist?')) {
      this.api.deletePlaylist(id).subscribe({
        next: () => {
          this.statusMessage = 'Playlist successfully deleted.';
          this.refreshPlaylists();
        },
        error: (err) => this.handleError(err)
      });
    }
  }

  private refreshPlaylists(): void {
    this.api.getMyPlaylists().subscribe({
      next: (playlists) => this.playlists = playlists,
      error: (err) => this.handleError(err)
    });
  }

  private refreshCountries(): void {
    this.api.getCountries().subscribe({
      next: (countries) => this.countries = countries,
      error: (err) => this.handleError(err)
    });
  }

  private handleError(err: any): void {
    console.error('API Error:', err);

    if (err.error) {
      // If the error is a stringified JSON, parse it to extract the message
      if (typeof err.error === 'string') {
        try {
          const parsedError = JSON.parse(err.error);
          this.errorMessage = parsedError.message || err.error;
        } catch {
          this.errorMessage = err.error;
        }
        return;
      }

      if (typeof err.error === 'object' && err.error.message) {
        this.errorMessage = err.error.message;
        return;
      }
    }

    this.errorMessage = err.message || 'An unexpected error occurred. Please try again.';
  }
}

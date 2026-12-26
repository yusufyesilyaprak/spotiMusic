import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// --- AUTHENTICATION INTERFACES ---
export interface LoginRequest {
  email: string;
  password: string
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  role: string;
}

// --- ENTITY INTERFACES ---
export interface Artist {
  id: number;
  name: string;
  country: string | null;
  biography: string | null;
  birthDate: string | null;
}

export interface Category {
  id: number;
  name: string;
  description: string | null;
}

export interface Song {
  id: number;
  name: string;
  duration: number;
  releaseDate: string | null;
  active: boolean;
  artist: {
    id: number;
    name: string;
  };
  category: {
    id: number;
    name: string;
  };
}

export interface Country {
  id: number;
  name: string;
}

export interface Playlist {
  id: number;
  name: string;
  description: string | null;
  songs?: Song[];
}

// --- CREATION REQUEST INTERFACES ---
export interface CreateArtistRequest {
  name: string;
  country: string;
  biography: string;
  birthDate: string | null;
}

export interface CreateCategoryRequest {
  name: string;
  description: string;
}

export interface CreateSongRequest {
  name: string;
  duration: number;
  releaseDate: string | null;
  active: boolean;
  artistId: number;
  categoryId: number;
}

export interface CreatePlaylistRequest {
  name: string;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  // --- AUTH ENDPOINTS ---
  register(payload: RegisterRequest): Observable<unknown> {
    return this.http.post(`${this.baseUrl}/auth/register`, payload);
  }

  login(payload: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/auth/login`, payload);
  }

  // --- SONG ENDPOINTS ---
  getSongs(): Observable<Song[]> {
    return this.http.get<Song[]>(`${this.baseUrl}/songs/getAll`);
  }

  deleteSong(songId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/songs/delete/${songId}`);
  }

  createSong(payload: CreateSongRequest): Observable<Song> {
    return this.http.post<Song>(`${this.baseUrl}/songs/create`, payload);
  }

  // --- ARTIST ENDPOINTS ---

  getCountries(): Observable<Country[]> {
    return this.http.get<Country[]>(`${this.baseUrl}/countries/getAll`);
  }

  getArtists(): Observable<Artist[]> {
    return this.http.get<Artist[]>(`${this.baseUrl}/artists/getAll`);
  }

  createArtist(payload: CreateArtistRequest): Observable<Artist> {
    return this.http.post<Artist>(`${this.baseUrl}/artists/create`, payload);
  }

  // --- CATEGORY ENDPOINTS ---
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.baseUrl}/categories/getAll`);
  }

  createCategory(payload: CreateCategoryRequest): Observable<Category> {
    return this.http.post<Category>(`${this.baseUrl}/categories/create`, payload);
  }

  // --- PLAYLIST ENDPOINTS ---
  createPlaylist(payload: CreatePlaylistRequest): Observable<Playlist> {
    return this.http.post<Playlist>(`${this.baseUrl}/playlists/create`, payload);
  }

  deletePlaylist(playlistId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/playlists/delete/${playlistId}`);
  }

  addSongToPlaylist(playlistId: number, songId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/playlists/${playlistId}/songs/${songId}`, {}, { responseType: 'text' });
  }

  removeSongFromPlaylist(playlistId: number, songId: number): Observable<unknown> {
    return this.http.delete(`${this.baseUrl}/playlists/${playlistId}/songs/${songId}`);
  }

  getMyPlaylists(): Observable<Playlist[]> {
    return this.http.get<Playlist[]>(`${this.baseUrl}/users/me/playlists`);
  }

  getPlaylistSongs(playlistId: number): Observable<Song[]> {
    return this.http.get<Song[]>(`${this.baseUrl}/playlists/${playlistId}/songs`);
  }
}

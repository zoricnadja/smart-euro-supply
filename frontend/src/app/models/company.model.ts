export interface Company {
  id: number;
  name: string;
  address?: string;
  city?: { id: number; name: string };
  country?: { id: number; name: string };
  latitude?: number;
  longitude?: number;
  imageUrls?: string[];
  proofUrls?: string[];
  ownerId?: number;
  ownerUsername?: string;
  ownerEmail?: string;
  denialReason?: string;
  status?: string;
}

export interface CompanyReview {
  companyId:number,
  approved:boolean,
  reason:string
}

export interface VehicleBrand{
  id:number;
  name: string;
}
export interface VehicleModel{
  id:number;
  name: string;
}

export interface CreateVehicleDTO{
  licensePlate: string;
  weightLimit: number;
  modelId: number;
}

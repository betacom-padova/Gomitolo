export interface AdoptionReq {
  adoptionID?: number;
  userID: number;
  catID: number;
  applicantFirstName: string;
  applicantLastName: string;
  applicantEmail: string;
  applicantPhoneNumber: string;
  message?: string;
  requestStatus?: string;
}

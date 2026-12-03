import Combine
import SwiftUI

struct BannerCarouselView: View {
    let banners: [NativeBanner]
    let onSelect: (NativeBanner) -> Void

    @State private var currentID: Int?
    private let timer = Timer.publish(every: 4.5, on: .main, in: .common).autoconnect()

    var body: some View {
        if !banners.isEmpty {
            TabView(selection: $currentID) {
                ForEach(banners) { banner in
                    Button {
                        onSelect(banner)
                    } label: {
                        ZStack(alignment: .bottomLeading) {
                            AsyncImage(url: banner.imageURL) { phase in
                                if let image = phase.image {
                                    image.resizable().scaledToFill()
                                } else {
                                    Color.accentColor.opacity(0.14)
                                }
                            }
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                            .clipped()

                            LinearGradient(
                                colors: [.clear, .black.opacity(0.16), .black.opacity(0.72)],
                                startPoint: .top,
                                endPoint: .bottom
                            )

                            if !banner.title.isEmpty {
                                Text(banner.title)
                                    .font(.headline)
                                    .foregroundStyle(.white)
                                    .lineLimit(2)
                                    .multilineTextAlignment(.leading)
                                    .padding(.horizontal, 16)
                                    .padding(.bottom, 34)
                            }
                        }
                    }
                    .buttonStyle(.plain)
                    .tag(Optional(banner.id))
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .automatic))
            .frame(height: 192)
            .onAppear {
                if currentID == nil { currentID = banners.first?.id }
            }
            .onReceive(timer) { _ in
                guard banners.count > 1 else { return }
                let activeID = currentID ?? banners[0].id
                if let idx = banners.firstIndex(where: { $0.id == activeID }) {
                    let nextIdx = (idx + 1) % banners.count
                    withAnimation(.easeInOut(duration: 0.45)) {
                        currentID = banners[nextIdx].id
                    }
                }
            }
        }
    }
}

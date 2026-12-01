const guide = {
  ko: {
    title: 'DearShot 사용 가이드', label: '사용 가이드', skip: '본문으로 건너뛰기',
    hero: '장면을 비추고,\n마음에 드는 구도로.',
    intro: '자동 추천으로 첫 컷을 찍는 법부터 가이드를 내 장면에 맞추고 갤러리에 저장하는 법까지.',
    start: '첫 촬영 시작하기', all: '기능별 목차', onPage: '이 가이드에서', privacy: '개인정보처리방침',
    quickTitle: '필요한 기능 바로 찾기',
    quickLinks: [['guide', '가이드 위치·크기 조절'], ['photos', '갤러리에 사진 저장'], ['help', '추천이 안 뜰 때']],
    enlarge: '캡처 크게 보기', viewerTitle: '실기기 캡처', close: '닫기',
    privacyUrl: 'https://quiet-lifter-473.notion.site/Dearshot-42912450961b8080b60ae38e8a2c82a8',
    heroAlt: '바다를 비춘 DearShot 화면에 반투명 촬영 가이드가 표시되어 있다',
    sections: [
      { id: 'start', category: '시작하기', title: '첫 촬영까지', lead: '처음이라면 이 순서로 앱을 열어보세요.', topics: [
        ['앱 열기와 카메라 권한', ['로그인 화면에서 표시된 소셜 로그인 또는 **비회원으로 시작하기**를 선택하세요. 소셜 로그인은 앱 언어와 설정에 따라 Google 또는 카카오가 표시됩니다.', '촬영 화면에 처음 들어가면 카메라 권한을 허용하세요. 이전에 거부했다면 화면의 **설정 열기**에서 카메라 권한을 바꿀 수 있어요.', 'AI 촬영 도움을 사용할지 선택하세요. 건너뛰어도 직접 구도를 고르고 사진을 찍을 수 있어요.']],
        ['자동 추천으로 첫 컷 찍기', ['AI 분석을 켜고 찍고 싶은 장면을 화면에 담으세요. 방향을 잡은 뒤 카메라를 잠시 유지하면 장면 인식과 구도 추천이 진행돼요.', '추천이 뜨면 큰 예시 사진이 상단 썸네일로 접혀요. 가이드에 인물 위치를 맞추고 화면 위의 한 줄 촬영 안내를 참고하세요.', '하단 가운데 셔터를 누르세요. 사진은 **이번 촬영 사진**에 들어가며, 기기 갤러리에는 원하는 사진을 따로 저장할 수 있어요.']]
      ]},
      { id: 'camera', category: '카메라', title: '카메라 조작', lead: '촬영하면서 자주 쓰는 버튼과 제스처를 확인하세요.', topics: [
        ['셔터·전후면 전환·플래시', ['**가운데 셔터**를 눌러 촬영하세요. 촬영 중에는 다음 촬영을 잠시 기다려야 해요.', '**오른쪽 아래 전환 아이콘**으로 전면·후면 카메라를 바꾸세요. **왼쪽 위 번개 아이콘**으로 플래시를 켜거나 끌 수 있어요. 플래시는 선택한 렌즈가 지원할 때만 쓸 수 있어요.']],
        ['배율과 초점', ['화면 아래의 배율을 탭하거나 미리보기에서 두 손가락을 벌리고 모아 줌을 조절하세요. 선택 가능한 배율은 기기와 렌즈에 따라 달라요.', '미리보기에서 초점을 맞출 부분을 한 번 탭하세요. 가이드 조정 모드에서는 드래그와 핀치가 가이드에 적용돼요.']]
      ]},
      { id: 'recommendations', category: '구도 추천', title: '추천과 직접 선택', lead: '받은 추천을 비교하거나 원하는 장소에서 직접 골라보세요.', topics: [
        ['추천 후보와 예시 사진', ['상단 구도 제목 옆에 좌우 버튼이 보이면 눌러 최대 세 개의 추천 구도를 넘겨 보세요. 선택이 바뀌면 가이드와 촬영 안내도 바뀌어요.', '탑바의 **예시 사진 썸네일**을 누르면 크게 볼 수 있어요. 닫으면 촬영 화면으로 돌아와요.']],
        ['장소와 구도 직접 고르기', ['추천 전에는 **구도 선택** 또는 **직접 선택**을 누르세요. 구도가 이미 있다면 상단 제목을 누르고 **다른 구도 선택**을 여세요.', '**장소 변경**에서 원하는 장소를 고른 다음 구도 카드를 눌러 예시와 안내를 보세요.', '**이 구도 적용**을 누르면 카메라에 가이드가 적용돼요.']],
        ['다른 장면에서 다시 추천받기', ['AI 분석을 켠 상태에서 구도 제목을 누르고 **현재 장면 다시 분석**을 선택하세요. 새로 찍을 방향을 잠시 유지하세요.', '구도를 확실히 고르지 못했다는 안내가 나오면 카메라 방향을 조금 바꿔 **다시 분석**하거나 **직접 선택**하세요.']]
      ], image: 'assets/example.jpg', caption: '실기기 화면 · 왼쪽부터 촬영 안내와 가이드, 탑바에서 다시 연 예시 사진'},
      { id: 'guide', category: '가이드', title: '가이드를 맞추고 숨기기', lead: '구도를 바꾸지 않고 아바타의 위치와 크기만 바꿀 수 있어요.', topics: [
        ['한 손으로 이동, 두 손으로 크기 조절', ['가이드가 보이는 촬영 화면에서 **아바타의 인물 영역**을 탭하세요.', '한 손가락으로 드래그해 옮기거나, 두 손가락을 벌리고 모아 크기를 바꾸세요.', '**초기화**를 누르면 기본 위치와 크기로 돌아가요. **완료**를 누르면 조정한 상태로 촬영을 계속할 수 있어요.']],
        ['가이드를 잠시 숨기기', ['상단의 구도 제목을 누르고 **가이드 표시**를 끄세요. 선택한 구도는 유지돼요.', '같은 메뉴에서 가이드 표시를 다시 켜세요.']]
      ], image: 'assets/adjust.jpg', caption: '실기기 화면 · 기본 가이드, 조정 모드, 오른쪽으로 이동한 모습'},
      { id: 'feedback', category: '첫 컷 피드백', title: '찍고 나서 팁 한 줄 받기', lead: '촬영 전 한 줄은 구도 안내이고, 촬영 뒤 한 줄은 다음 컷에 적용할 팁이에요.', topics: [
        ['첫 컷 피드백 받기', ['**AI 분석을 켜고 자동 추천 구도를 적용**하세요. 가이드를 화면에 표시한 상태에서 사진을 찍으세요.', '첫 사진 저장 후 분석이 끝나면 카메라 상단에 팁이 나와요. 예를 들어 인물의 위치나 화면에 남길 여백을 조정해 볼 수 있어요.', '피드백은 같은 추천·구도 조합에 한 번 요청돼요. 직접 고른 구도로 찍거나 AI 분석 또는 가이드 표시를 끄면 이 흐름은 시작되지 않아요.']]
      ]},
      { id: 'photos', category: '사진', title: '찍은 사진 보고 저장하기', lead: '추천이나 가이드를 확인한 뒤 원하는 컷을 기기 갤러리에 저장하세요.', topics: [
        ['이번 촬영 사진 열기', ['카메라 왼쪽 아래 사진 아이콘 또는 **마이페이지 → 이번 촬영 사진**을 누르세요.', '사진을 탭하면 크게 볼 수 있어요. 좌우로 밀거나 화면의 양쪽 버튼을 눌러 이웃 사진으로 이동하세요. 목록에는 이번 앱 실행에서 찍은 사진이 표시돼요.']],
        ['기기 갤러리에 저장', ['크게 열린 사진에서 **갤러리에 저장**을 누르고 **저장 완료** 표시를 확인하세요.', '저장된 사진은 기기의 갤러리 앱에서 볼 수 있어요. Android 9 이하에서 저장소 권한 안내가 뜨면 설정에서 허용하고 다시 시도하세요.']]
      ]},
      { id: 'account', category: '마이페이지', title: '계정과 개인정보 설정', lead: '카메라 오른쪽 위 프로필 아이콘으로 들어가세요.', topics: [
        ['AI 분석 켜기·끄기', ['**촬영 설정 → AI 분석**에서 선택을 바꿀 수 있어요. 켤 때는 안내를 읽고 동의하세요.', 'AI 분석을 꺼도 일반 촬영과 수동 구도 선택을 이용할 수 있어요. 자세한 데이터 처리 내용은 **서비스 정보 → 개인정보처리방침**에서 확인하세요.']],
        ['게스트 로그인과 계정 관리', ['게스트는 마이페이지의 **로그인** 버튼으로 회원 로그인 화면을 열 수 있어요.', '회원은 **계정 → 로그아웃** 또는 **회원 탈퇴**를 선택하고 확인할 수 있어요. 탈퇴하면 서버 계정 데이터 삭제가 시작되며, 기기 갤러리에 저장한 사진은 남아요.']]
      ]},
      { id: 'help', category: '문제 해결', title: '잘 안 될 때', lead: '촬영 흐름에서 막히기 쉬운 상황을 확인하세요.', topics: [
        ['카메라가 안 열려요', ['Android 설정에서 DearShot에 카메라 권한이 있는지 확인하세요. 미리보기 오류가 보이면 **다시 시도**를 누르세요.']],
        ['추천이나 피드백이 안 나와요', ['마이페이지에서 AI 분석이 켜졌는지, 인터넷이 연결되어 있는지 확인하세요.', '추천은 화면을 잠시 유지한 뒤에도 장면에 맞는 결과가 없을 수 있어요. 방향을 바꾸거나 **직접 선택**으로 촬영을 이어가세요.', '피드백은 자동 추천과 가이드를 켠 첫 컷에 한해 요청돼요. 사진이 저장된 뒤 잠시 기다려 보세요.']],
        ['앱 시작 또는 저장이 막혀요', ['인터넷 연결 안내가 나오면 연결을 확인한 뒤 **다시 시도**를 누르세요. 점검 또는 필수 업데이트 안내가 나오면 화면의 안내를 따르세요.', '갤러리에 저장되지 않으면 사진 미리보기의 **다시 저장**을 누르고, 저장소 권한 요청이 있는 경우 허용하세요.']]
      ]}
    ],
  },
  en: {
    title: 'DearShot User Guide', label: 'User guide', skip: 'Skip to content',
    hero: 'Find a frame.\nMake it yours.',
    intro: 'Take your first guided shot, fit the overlay to your scene, and keep your favorite photos.',
    start: 'Take your first shot', all: 'Browse features', onPage: 'In this guide', privacy: 'Privacy policy',
    quickTitle: 'Find an answer quickly',
    quickLinks: [['guide', 'Move or resize the guide'], ['photos', 'Save a photo to your gallery'], ['help', 'A recommendation isn’t showing']],
    enlarge: 'Enlarge screenshot', viewerTitle: 'Android device screenshot', close: 'Close',
    privacyUrl: 'https://quiet-lifter-473.notion.site/42912450961b80f1be02d8796fa47a74',
    heroAlt: 'A translucent DearShot composition guide over a beach scene in the Android camera preview',
    sections: [
      { id: 'start', category: 'Get started', title: 'Take your first shot', lead: 'Follow these steps the first time you open DearShot.', topics: [
        ['Open DearShot and allow camera access', ['Choose the sign-in provider shown or **Start as a guest**. Google or Kakao may appear depending on the app language and configuration.', 'Allow camera access when you first open the camera. If you previously declined, use **Open app settings** to grant access.', 'Choose whether to enable AI camera assistance. If you skip it, you can still choose a guide manually and take photos.']],
        ['Take a shot with a recommended guide', ['Enable AI analysis, frame the scene, and hold the camera steady for a moment while DearShot analyzes it.', 'When a recommendation arrives, the large sample photo shrinks into the top bar. Use the overlay to position your subject and read the short shooting instruction above the preview.', 'Tap the shutter. The shot appears in **Photos from this session**, where you can save it to the device gallery.']]
      ]},
      { id: 'camera', category: 'Camera', title: 'Camera controls', lead: 'Use the controls and gestures on the shooting screen.', topics: [
        ['Shutter, front and rear cameras, and flash', ['Tap the **center shutter** to take a photo. Wait for the current shot to finish before taking another.', 'Use the **bottom-right camera switch** to change cameras. Tap the **top-left lightning icon** to toggle flash when the selected camera supports it.']],
        ['Zoom and focus', ['Tap an available zoom ratio below the preview, or pinch in and out. Available ratios depend on your device and camera.', 'Tap anywhere you want to focus in the preview. While adjusting a guide, drag and pinch instead change the overlay.']]
      ]},
      { id: 'recommendations', category: 'Compositions', title: 'Recommendations and manual selection', lead: 'Compare suggested compositions or choose one by scene.', topics: [
        ['Browse recommendations and sample photos', ['When arrows are shown beside the composition title, use them to browse up to three recommendations. The guide and instruction change with your selection.', 'Tap the **sample photo thumbnail** in the top bar to open it at a larger size. Close it to go back to the camera.']],
        ['Choose a scene and composition', ['Before a recommendation appears, use **Choose a composition** or **Choose manually**. If a guide is already active, tap its title and open **Choose a composition**.', 'Use the scene picker to select a location. Tap a composition card to see its photo and shooting instruction.', 'Tap the apply button to put the selected guide on the camera.']],
        ['Analyze a different scene', ['With AI analysis enabled, tap the composition title and choose **Analyze this scene again**. Frame the new scene and hold the camera steady.', 'If DearShot cannot find a confident match, try reframing and analyzing again, or select a guide manually.']]
      ], image: 'assets/example.jpg', caption: 'Android device capture · Shooting instruction and overlay on the left, reopened sample photo on the right'},
      { id: 'guide', category: 'Overlay', title: 'Adjust or hide the guide', lead: 'Move or resize the avatar while keeping your selected composition.', topics: [
        ['Drag to move and pinch to resize', ['With the guide visible, tap the **subject area of the overlay**.', 'Drag with one finger to move it. Pinch with two fingers to resize it.', 'Use **Reset** to restore the original position and size. Tap **Done** to continue shooting with your adjustments.']],
        ['Hide the overlay', ['Tap the composition title and turn off **Show guide**. Your composition stays selected.', 'Use the same menu to show the overlay again.']]
      ], image: 'assets/adjust.jpg', caption: 'Android device capture · Original overlay, adjustment mode, and the overlay after dragging right'},
      { id: 'feedback', category: 'First-shot feedback', title: 'Get a tip after your first shot', lead: 'The shooting instruction helps you frame the photo. First-shot feedback suggests a change for the next shot.', topics: [
        ['Request feedback by taking a photo', ['Enable AI analysis and apply an **automatically recommended composition**. Keep the guide visible when you take the shot.', 'Once the first photo is saved and analyzed, a short tip can appear at the top of the camera. It may suggest a change to your subject placement or framing.', 'DearShot requests feedback once for each recommendation and composition pair. Manual guides, hidden guides, and AI-off shooting do not start this flow.']]
      ]},
      { id: 'photos', category: 'Photos', title: 'Review and save your photos', lead: 'Open the shots you just took and save the ones you want to keep.', topics: [
        ['Open photos from this session', ['Use the photo icon at the bottom left of the camera or **My page → Photos from this session**.', 'Tap a photo to enlarge it. Swipe left or right or use the side buttons to move between photos. The list shows photos from the current app session.']],
        ['Save to the device gallery', ['Open a photo and tap **Save to gallery**. Wait for the saved confirmation.', 'Open your device’s gallery app to find the saved photo. On Android 9 or earlier, allow storage access if prompted and try again.']]
      ]},
      { id: 'account', category: 'My page', title: 'Account and privacy settings', lead: 'Tap the profile icon in the upper-right corner of the camera.', topics: [
        ['Turn AI analysis on or off', ['Go to **Camera settings → AI analysis**. If turning it on, read the notice and confirm your choice.', 'You can still take photos and choose a guide manually with AI off. See **About DearShot → Privacy policy** for details about how data is handled.']],
        ['Sign in, sign out, or delete your account', ['Guests can open the sign-in screen from **My page**.', 'Members can choose **Account → Sign out** or **Delete account** and confirm. Deletion starts removal of server-side account data. Photos saved in your device gallery stay on your device.']]
      ]},
      { id: 'help', category: 'Troubleshooting', title: 'If something doesn’t work', lead: 'Check the relevant steps before trying again.', topics: [
        ['The camera won’t open', ['Check DearShot’s camera permission in Android settings. If the preview reports an error, tap **Try again**.']],
        ['A recommendation or tip isn’t showing', ['Check your connection and whether AI analysis is enabled in **My page**.', 'Try reframing and holding steady again. If there is no confident match, choose a composition manually and keep shooting.', 'Tips are requested for the first eligible shot taken with a recommended guide visible. Wait until the photo has been saved and processed.']],
        ['The app won’t start or a photo won’t save', ['On a connection screen, check your network and tap **Try again**. If DearShot shows a maintenance or required update screen, follow its instructions.', 'In the photo preview, tap **Try saving again** and allow storage access if your device asks for it.']]
      ]}
    ],
  },
};
